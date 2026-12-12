package net.osipiuk.bucklog.domain

import kotlin.random.Random
import kotlin.time.Instant

enum class EntryStatus { PENDING, SYNCED, INVALID }

/** One expense (or refund, when [amountMinor] is negative). */
data class Entry(
    val id: String,
    val timestamp: Instant,
    val who: String,
    val what: String,
    val category: String,
    val amountMinor: Long,
    val currency: String,
    /** Exchange rate to the main currency as a decimal string; null for the main currency or not fetched yet. */
    val rate: String?,
    val status: EntryStatus,
    /** A gift: hidden from everyone but [who] in the app until then (SPEC §5.8). Null = never hidden. */
    val hiddenUntil: Instant? = null,
) {
    val isRefund: Boolean get() = amountMinor < 0

    /** Whether [me] may see this entry at [now]: not a gift, the gift's owner, or the grace period is over. */
    fun isVisibleTo(me: String?, now: Instant): Boolean = hiddenUntil == null || now >= hiddenUntil || who == me

    /** A gift still hidden from the others at [now] (its owner sees it marked). */
    fun isHiddenGift(now: Instant): Boolean = hiddenUntil != null && now < hiddenUntil
}

data class Category(val name: String, val emoji: String?, val archived: Boolean = false)

private const val ID_ALPHABET = "abcdefghijklmnopqrstuvwxyz234567"

/** Short random row ID (8 base32 chars, ~10^12 values) used to match rows between app and sheet. */
fun newEntryId(random: Random = Random.Default): String =
    String(CharArray(8) { ID_ALPHABET[random.nextInt(ID_ALPHABET.length)] })
