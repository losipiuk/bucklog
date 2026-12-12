package net.osipiuk.bucklog.domain

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlin.time.Instant

/** Gifts (SPEC §5.8): entries the others don't see in the app for a grace period. */
object Gifts {
    const val DEFAULT_MONTHS = 3

    /** Grace periods offered in Settings, in months. */
    val MONTH_OPTIONS = listOf(1, 3, 6, 12)

    /** When a gift recorded [now] becomes visible to everyone: [months] calendar months later, in whole seconds. */
    fun hiddenUntil(now: Instant, months: Int, tz: TimeZone): Instant =
        Instant.fromEpochSeconds(now.plus(months, DateTimeUnit.MONTH, tz).epochSeconds)

    /** Parses the stored setting; anything unexpected falls back to [DEFAULT_MONTHS]. */
    fun parseMonths(stored: String?): Int = stored?.toIntOrNull()?.takeIf { it > 0 } ?: DEFAULT_MONTHS
}
