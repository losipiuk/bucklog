package net.osipiuk.bucklog.data

import net.osipiuk.bucklog.domain.Entry
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

/** An entry that disappeared from the sheet, kept so it can be restored. */
data class RemovedEntry(val entry: Entry, val removedAt: Instant)

/** One queued local change. */
data class OutboxOp(val seq: Long, val kind: Kind, val entryId: String) {
    enum class Kind { UPSERT, DELETE }
}

enum class SyncErrorKind {
    /** Google authorization expired or was revoked: the user has to sign in again. */
    AUTH,

    /** The sheet is gone or no longer shared with this account: pick it again. */
    ACCESS,

    /** No network; sync resumes by itself. */
    OFFLINE,
    OTHER,
}

data class SyncStatus(
    val lastSuccess: Instant?,
    /** Message of the last failed sync; cleared by the next successful one. */
    val error: String?,
    /** Set when a write didn't land as expected (e.g. a collision); cleared by the next clean push. */
    val warning: String?,
    val errorKind: SyncErrorKind?,
    val pendingChanges: Long,
    /** When the longest-waiting pending change was queued (epoch 0 if unknown); null when nothing is pending. */
    val oldestPending: Instant? = null,
) {
    /** The traffic light of the sync indicator on the main screen (SPEC §6.9), as of [now]. */
    fun health(now: Instant): SyncHealth = when {
        warning != null || (errorKind != null && errorKind != SyncErrorKind.OFFLINE) -> SyncHealth.PROBLEM
        pendingChanges == 0L -> SyncHealth.SYNCED
        else -> {
            val waiting = now - (oldestPending ?: now)
            when {
                waiting < FRESH -> SyncHealth.PENDING
                waiting < STUCK -> SyncHealth.SLOW
                else -> SyncHealth.PROBLEM
            }
        }
    }

    /** How long the longest-waiting change has been pending, as of [now]; null when nothing is. */
    fun waitingFor(now: Instant): Duration? = oldestPending?.takeIf { pendingChanges > 0 }?.let { (now - it).coerceAtLeast(Duration.ZERO) }

    companion object {
        const val LAST_SUCCESS = "sync_last_success"
        const val ERROR = "sync_error"
        const val ERROR_KIND = "sync_error_kind"
        const val WARNING = "sync_warning"
        const val DRIVE_VERSION = "sync_drive_version"

        /** Set once year-tab column formats were (re)applied to every tab of this spreadsheet. */
        const val FORMATS_APPLIED = "sync_formats_applied"

        /** Pending changes younger than this are normal (the upload is on its way). */
        val FRESH: Duration = 1.minutes

        /** Pending longer than this means sync is stuck. */
        val STUCK: Duration = 10.minutes
    }
}

enum class SyncHealth {
    /** Nothing pending, no error: green. */
    SYNCED,

    /** Changes pending for under [SyncStatus.FRESH]: still green. */
    PENDING,

    /** Changes pending between [SyncStatus.FRESH] and [SyncStatus.STUCK]: yellow. */
    SLOW,

    /** A sync error or a failed write, or changes pending over [SyncStatus.STUCK]: red. */
    PROBLEM,
}
