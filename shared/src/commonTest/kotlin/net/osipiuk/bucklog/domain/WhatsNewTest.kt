package net.osipiuk.bucklog.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class WhatsNewTest {
    private val notes = listOf(ReleaseNotes(9, listOf("nine")), ReleaseNotes(11, listOf("eleven")), ReleaseNotes(12, listOf("twelve")))

    @Test
    fun showsEveryReleaseSinceTheLastSeenOneNewestFirst() {
        assertEquals(listOf(12, 11), WhatsNew.pending(notes, lastSeen = 9, current = 12).map { it.versionCode })
        assertEquals(listOf(11), WhatsNew.pending(notes, lastSeen = 10, current = 11).map { it.versionCode })
    }

    @Test
    fun nothingWhenAlreadySeenOrTheReleaseHasNoNotes() {
        assertEquals(emptyList(), WhatsNew.pending(notes, lastSeen = 12, current = 12))
        assertEquals(emptyList(), WhatsNew.pending(notes, lastSeen = 11, current = 10), "a downgrade shows nothing")
        assertEquals(emptyList(), WhatsNew.pending(notes, lastSeen = 12, current = 13), "a release without notes")
    }

    @Test
    fun unreleasedNotesAreNeverShown() {
        val withUnreleased = notes + ReleaseNotes(WhatsNew.UNRELEASED, listOf("soon"))
        assertEquals(listOf(12, 11), WhatsNew.pending(withUnreleased, lastSeen = 10, current = 12).map { it.versionCode })
        assertEquals(emptyList(), WhatsNew.pending(withUnreleased, lastSeen = 12, current = 12))
    }

    @Test
    fun updateFromBeforeTheScreenExistedShowsOnlyTheCurrentRelease() {
        assertEquals(listOf(11), WhatsNew.pending(notes, lastSeen = null, current = 11).map { it.versionCode })
    }
}
