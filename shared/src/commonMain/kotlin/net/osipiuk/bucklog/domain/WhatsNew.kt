package net.osipiuk.bucklog.domain

/** What one release brought, in the user's words (SPEC §5.9). [versionCode] is androidApp's versionCode. */
data class ReleaseNotes(val versionCode: Int, val items: List<String>)

/** The "What's new" screen shown once after an update (SPEC §5.9). */
object WhatsNew {
    /** Setting key: the versionCode whose notes were last shown (or skipped, on a fresh install). */
    const val SEEN_KEY = "whats_new_seen"

    /** versionCode of notes collected for the next release; scripts/release.sh replaces it. Never shown. */
    const val UNRELEASED = Int.MAX_VALUE

    /**
     * Notes to show on the [current] version, newest first: every release after [lastSeen] up to [current].
     * A null [lastSeen] means an update from a version before this screen existed: just [current]'s notes.
     */
    fun pending(notes: List<ReleaseNotes>, lastSeen: Int?, current: Int): List<ReleaseNotes> {
        val since = lastSeen ?: (current - 1)
        return notes.filter { it.versionCode in (since + 1)..current }.sortedByDescending { it.versionCode }
    }
}
