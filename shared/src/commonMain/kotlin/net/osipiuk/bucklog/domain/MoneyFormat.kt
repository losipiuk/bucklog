package net.osipiuk.bucklog.domain

import kotlin.math.absoluteValue

/** Formats minor units with a fixed number of decimals, e.g. 353000 → "3 530.00". The app always uses a dot. */
class MoneyFormat(
    private val decimalSeparator: Char = '.',
    private val groupingSeparator: Char = ' ',
) {
    fun format(minorUnits: Long, digits: Int): String {
        val sign = if (minorUnits < 0) "-" else ""
        val abs = minorUnits.absoluteValue.toString().padStart(digits + 1, '0')
        val whole = abs.dropLast(digits).reversed().chunked(3).joinToString(groupingSeparator.toString()).reversed()
        val fraction = abs.takeLast(digits)
        return if (digits == 0) "$sign$whole" else "$sign$whole$decimalSeparator$fraction"
    }

    fun format(minorUnits: Long, currency: String): String = format(minorUnits, Currencies.digits(currency))

    fun formatWithCode(minorUnits: Long, currency: String): String = "${format(minorUnits, currency)} $currency"

    /** With the currency's symbol where it's usually written: "$10.99", "-€5.00", "10.99 zł", "10.00 CHF". */
    fun formatWithSymbol(minorUnits: Long, currency: String): String {
        val c = Currencies.find(currency)
        val symbol = c?.symbol ?: currency
        if (c?.symbolFirst != true) return "${format(minorUnits, currency)} $symbol"
        val sign = if (minorUnits < 0) "-" else ""
        return "$sign$symbol${format(minorUnits.absoluteValue, currency)}"
    }
}
