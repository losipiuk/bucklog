package net.osipiuk.bucklog.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class MoneyFormatTest {
    private val format = MoneyFormat(decimalSeparator = ',', groupingSeparator = ' ')

    @Test
    fun formatsWithFixedDecimals() {
        assertEquals("0,00", format.format(0, 2))
        assertEquals("0,05", format.format(5, 2))
        assertEquals("35,30", format.format(3530, 2))
        assertEquals("1 234 567,89", format.format(123456789, 2))
        assertEquals("-199,00", format.format(-19900, 2))
    }

    @Test
    fun usesCurrencyDigits() {
        assertEquals("3 530", format.format(3530, "JPY"))
        assertEquals("3,530", format.format(3530, "TND"))
        assertEquals("35,30 EUR", format.formatWithCode(3530, "EUR"))
    }

    @Test
    fun placesCurrencySymbol() {
        assertEquals("$10,99", format.formatWithSymbol(1099, "USD"))
        assertEquals("-€5,00", format.formatWithSymbol(-500, "EUR"))
        assertEquals("¥3 530", format.formatWithSymbol(3530, "JPY"))
        assertEquals("10,99 zł", format.formatWithSymbol(1099, "PLN"))
        assertEquals("10,00 CHF", format.formatWithSymbol(1000, "CHF"))
        assertEquals("10,00 XYZ", format.formatWithSymbol(1000, "XYZ"))
    }
}
