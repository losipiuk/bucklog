package net.osipiuk.bucklog

import net.osipiuk.bucklog.ui.EnglishStrings
import net.osipiuk.bucklog.ui.PolishStrings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ReleaseNotesTest {
    @Test fun everyReleaseHasNotesInBothLanguages() {
        val en = EnglishStrings.releaseNotes.associate { it.versionCode to it.items.size }
        val pl = PolishStrings.releaseNotes.associate { it.versionCode to it.items.size }
        assertEquals(en, pl, "same releases, same number of items")
        assertTrue(en.values.all { it > 0 })
    }

    @Test fun notesNeverAheadOfTheNextRelease() {
        // The release script bumps versionCode by one, so notes may exist for at most the next release.
        val newest = EnglishStrings.releaseNotes.maxOf { it.versionCode }
        assertTrue(newest <= BuildConfig.VERSION_CODE + 1, "notes for $newest but this build is ${BuildConfig.VERSION_CODE}")
    }
}
