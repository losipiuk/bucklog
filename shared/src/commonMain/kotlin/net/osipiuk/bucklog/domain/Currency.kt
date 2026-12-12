package net.osipiuk.bucklog.domain

/**
 * An ISO 4217 currency; [digits] is the number of minor-unit digits (2 for PLN, 0 for JPY).
 * [symbol] marks amounts (the code itself when there's no well-known symbol); [symbolFirst] puts it
 * before the number ("$10.99") rather than after ("10.99 zł").
 */
data class Currency(
    val code: String,
    val digits: Int,
    val name: String,
    val symbol: String = code,
    val symbolFirst: Boolean = false,
)

object Currencies {
    val all: List<Currency> = listOf(
        Currency("PLN", 2, "Polish złoty", "zł"),
        Currency("EUR", 2, "Euro", "€", symbolFirst = true),
        Currency("USD", 2, "US dollar", "$", symbolFirst = true),
        Currency("GBP", 2, "British pound", "£", symbolFirst = true),
        Currency("CHF", 2, "Swiss franc"),
        Currency("CZK", 2, "Czech koruna", "Kč"),
        Currency("HUF", 2, "Hungarian forint", "Ft"),
        Currency("SEK", 2, "Swedish krona", "kr"),
        Currency("NOK", 2, "Norwegian krone", "kr"),
        Currency("DKK", 2, "Danish krone", "kr"),
        Currency("ISK", 0, "Icelandic króna", "kr"),
        Currency("RON", 2, "Romanian leu", "lei"),
        Currency("RSD", 2, "Serbian dinar"),
        Currency("UAH", 2, "Ukrainian hryvnia", "₴", symbolFirst = true),
        Currency("TRY", 2, "Turkish lira", "₺", symbolFirst = true),
        Currency("GEL", 2, "Georgian lari", "₾", symbolFirst = true),
        Currency("ILS", 2, "Israeli shekel", "₪", symbolFirst = true),
        Currency("AED", 2, "UAE dirham"),
        Currency("EGP", 2, "Egyptian pound"),
        Currency("MAD", 2, "Moroccan dirham"),
        Currency("TND", 3, "Tunisian dinar"),
        Currency("ZAR", 2, "South African rand", "R", symbolFirst = true),
        Currency("CAD", 2, "Canadian dollar", "C$", symbolFirst = true),
        Currency("MXN", 2, "Mexican peso", "MX$", symbolFirst = true),
        Currency("BRL", 2, "Brazilian real", "R$", symbolFirst = true),
        Currency("ARS", 2, "Argentine peso", "AR$", symbolFirst = true),
        Currency("AUD", 2, "Australian dollar", "A$", symbolFirst = true),
        Currency("NZD", 2, "New Zealand dollar", "NZ$", symbolFirst = true),
        Currency("JPY", 0, "Japanese yen", "¥", symbolFirst = true),
        Currency("KRW", 0, "South Korean won", "₩", symbolFirst = true),
        Currency("CNY", 2, "Chinese yuan", "CN¥", symbolFirst = true),
        Currency("HKD", 2, "Hong Kong dollar", "HK$", symbolFirst = true),
        Currency("SGD", 2, "Singapore dollar", "S$", symbolFirst = true),
        Currency("THB", 2, "Thai baht", "฿", symbolFirst = true),
        Currency("VND", 0, "Vietnamese dong", "₫"),
        Currency("IDR", 2, "Indonesian rupiah", "Rp", symbolFirst = true),
        Currency("INR", 2, "Indian rupee", "₹", symbolFirst = true),
    )

    private val byCode = all.associateBy { it.code }

    fun find(code: String): Currency? = byCode[code.uppercase()]

    /** Minor-unit digits; unknown codes are treated as having 2. */
    fun digits(code: String): Int = find(code)?.digits ?: 2
}
