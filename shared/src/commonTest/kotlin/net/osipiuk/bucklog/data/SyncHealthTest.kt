package net.osipiuk.bucklog.data

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class SyncHealthTest {
    private val now = Instant.parse("2026-12-13T12:00:00Z")
    private fun status(pending: Long = 0, queuedAgo: kotlin.time.Duration? = null, kind: SyncErrorKind? = null, warning: String? = null) =
        SyncStatus(lastSuccess = now, error = kind?.name, warning = warning, errorKind = kind, pendingChanges = pending, oldestPending = queuedAgo?.let { now - it })

    @Test
    fun greenWhenSyncedOrJustAdded() {
        assertEquals(SyncHealth.SYNCED, status().health(now))
        assertEquals(SyncHealth.PENDING, status(pending = 2, queuedAgo = 30.seconds).health(now))
    }

    @Test
    fun yellowAfterAMinuteRedAfterTen() {
        assertEquals(SyncHealth.SLOW, status(pending = 2, queuedAgo = 1.minutes).health(now))
        assertEquals(SyncHealth.SLOW, status(pending = 2, queuedAgo = 9.minutes).health(now))
        assertEquals(SyncHealth.PROBLEM, status(pending = 2, queuedAgo = 10.minutes).health(now))
    }

    @Test
    fun redOnErrorsAndFailedWritesEvenWhenFresh() {
        assertEquals(SyncHealth.PROBLEM, status(kind = SyncErrorKind.AUTH).health(now), "broken sync with nothing pending is still red")
        assertEquals(SyncHealth.PROBLEM, status(pending = 1, queuedAgo = 5.seconds, kind = SyncErrorKind.OTHER).health(now))
        assertEquals(SyncHealth.PROBLEM, status(warning = "2").health(now))
    }

    @Test
    fun offlineAloneIsNotRedTheAgeDecides() {
        assertEquals(SyncHealth.SYNCED, status(kind = SyncErrorKind.OFFLINE).health(now))
        assertEquals(SyncHealth.PENDING, status(pending = 1, queuedAgo = 10.seconds, kind = SyncErrorKind.OFFLINE).health(now))
        assertEquals(SyncHealth.PROBLEM, status(pending = 1, queuedAgo = 30.minutes, kind = SyncErrorKind.OFFLINE).health(now))
    }

    @Test
    fun unknownQueueTimeCountsAsLongAgo() {
        // Rows queued before migration 5 have no time; they're reported as queued at the epoch.
        assertEquals(SyncHealth.PROBLEM, status(pending = 1).copy(oldestPending = Instant.fromEpochMilliseconds(0)).health(now))
        assertEquals(5.minutes, status(pending = 1, queuedAgo = 5.minutes).waitingFor(now))
        assertEquals(null, status().waitingFor(now))
    }
}
