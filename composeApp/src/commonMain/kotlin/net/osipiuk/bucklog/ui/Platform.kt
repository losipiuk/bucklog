package net.osipiuk.bucklog.ui

import androidx.compose.runtime.Composable

/** Things only the host platform can do. Implemented in androidApp (and later iosApp). */
interface Platform {
    /** Lets the user choose a Google account and grant access; returns its email, or null when cancelled. */
    suspend fun signIn(): String?

    /** Asks Google to authorize [email] again (e.g. after access was revoked); true when granted. */
    suspend fun reauthorize(email: String): Boolean

    /** Opens Google Picker for spreadsheets; returns null when cancelled. */
    suspend fun pickSheet(preselectFileId: String?): PickedSheet?

    /** Schedules a background sync with the sheet (runs when online, survives the app closing). */
    fun requestSync()

    /** Shows a short confirmation and closes the app (the Add flow's last step). */
    fun finishWithMessage(message: String)

    /** Opens the system share sheet with [text] (WhatsApp, SMS, email…). */
    fun shareText(text: String, title: String)

    /** Whether [addQuickTile] can show the system's one-tap "Add tile?" prompt (Android 13+). */
    val canAddQuickTile: Boolean

    /** Offers to add Bucklog's quick-add tile to Quick Settings. */
    fun addQuickTile()

    /** Opens a web link (e.g. the family sheet in Google Sheets). */
    fun openUrl(url: String)

    /** Handles the system back gesture while [enabled]. */
    @Composable
    fun BackHandler(enabled: Boolean, onBack: () -> Unit)

    val deviceCurrency: String
    val timeZoneId: String

    /** This build's versionCode and versionName (for "What's new", SPEC §5.9). */
    val appVersionCode: Int
    val appVersionName: String

    /** Debug build: shows developer tools such as demo data. */
    val isDebugBuild: Boolean

    /** ISO 639 language of the UI, e.g. "en". */
    val language: String

    /** ISO 3166 country of the device's region, e.g. "PL"; empty when unknown. */
    val country: String

    /** Language for a new sheet's default categories: the region wins, so English UI in Poland gets Polish names. */
    val contentLanguage: String get() = if (country == "PL") "pl" else language

    /** Spreadsheet locale for a new sheet, e.g. "pl_PL" (Sheets rejects Android's -u- extensions). */
    val sheetLocale: String get() = if (country.isEmpty()) language else "${contentLanguage}_$country"
}

data class PickedSheet(val id: String, val name: String)
