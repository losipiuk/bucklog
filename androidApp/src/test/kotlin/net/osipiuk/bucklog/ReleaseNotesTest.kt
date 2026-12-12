package net.osipiuk.bucklog

import net.osipiuk.bucklog.domain.WhatsNew.UNRELEASED
import net.osipiuk.bucklog.ui.whatsnew.englishReleaseNotes
import net.osipiuk.bucklog.ui.whatsnew.polishReleaseNotes
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ReleaseNotesTest {
    @Test fun everyReleaseHasNotesInBothLanguages() {
        val en = englishReleaseNotes.map { it.versionCode to it.items.size }
        val pl = polishReleaseNotes.map { it.versionCode to it.items.size }
        assertEquals(en, pl, "same releases in the same order, same number of items")
        assertTrue(en.all { (_, items) -> items > 0 })
    }

    @Test fun unreleasedNotesAreOneEntryAtTheTop() {
        val codes = englishReleaseNotes.map { it.versionCode }
        assertTrue(codes.count { it == UNRELEASED } <= 1, "collect upcoming notes in a single UNRELEASED entry")
        assertEquals(codes.sortedDescending(), codes, "newest first, UNRELEASED at the top")
    }

    @Test fun releasedNotesAreNeverAheadOfThisBuild() {
        // Only scripts/release.sh stamps a versionCode, together with the version bump.
        val released = englishReleaseNotes.map { it.versionCode }.filter { it != UNRELEASED }
        assertTrue(released.all { it <= BuildConfig.VERSION_CODE }, "notes for $released but this build is ${BuildConfig.VERSION_CODE}")
    }
}
