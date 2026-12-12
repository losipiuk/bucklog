package net.osipiuk.bucklog.domain

import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Instant

class GiftsTest {
    private val warsaw = TimeZone.of("Europe/Warsaw")

    @Test
    fun hiddenForCalendarMonthsInWholeSeconds() {
        val now = Instant.parse("2026-11-30T10:15:30.789Z")
        assertEquals(Instant.parse("2027-02-28T10:15:30Z"), Gifts.hiddenUntil(now, 3, warsaw), "clamped to the month's last day")
        assertEquals(Instant.parse("2027-11-30T10:15:30Z"), Gifts.hiddenUntil(now, 12, warsaw))
    }

    @Test
    fun parsesMonthsSetting() {
        assertEquals(3, Gifts.parseMonths(null))
        assertEquals(6, Gifts.parseMonths("6"))
        assertEquals(Gifts.OFF, Gifts.parseMonths("0"))
        assertEquals(3, Gifts.parseMonths("-1"))
        assertEquals(3, Gifts.parseMonths("x"))
    }

    @Test
    fun visibleToOwnerAlwaysAndToOthersAfterTheDate() {
        val until = Instant.parse("2026-12-01T00:00:00Z")
        val gift = Entry("a", Instant.parse("2026-09-01T00:00:00Z"), "Anna", "Watch", "Gifts", 100, "PLN", null, EntryStatus.SYNCED, until)
        val before = Instant.parse("2026-11-30T23:59:59Z")
        assertTrue(gift.isVisibleTo("Anna", before))
        assertFalse(gift.isVisibleTo("Łukasz", before))
        assertFalse(gift.isVisibleTo(null, before))
        assertTrue(gift.isVisibleTo("Łukasz", until))
        assertTrue(gift.isHiddenGift(before))
        assertFalse(gift.isHiddenGift(until))
        assertTrue(gift.copy(hiddenUntil = null).isVisibleTo("Łukasz", before))
    }
}
