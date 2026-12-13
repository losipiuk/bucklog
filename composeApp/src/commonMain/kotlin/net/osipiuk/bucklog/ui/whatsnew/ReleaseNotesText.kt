package net.osipiuk.bucklog.ui.whatsnew

import net.osipiuk.bucklog.domain.ReleaseNotes
import net.osipiuk.bucklog.domain.WhatsNew.UNRELEASED

// "What's new" notes (SPEC §5.9), newest first, in English and Polish.
//
// Collect them as you go: every user-visible change adds a bullet to the UNRELEASED entry at the top of BOTH
// lists, in the same PR (start a new UNRELEASED entry if the top one already has a version code).
// scripts/release.sh replaces UNRELEASED with the new versionCode in the release commit, which freezes those
// notes for that release. UNRELEASED notes are never shown in the app.

val englishReleaseNotes = listOf(
    ReleaseNotes(
        UNRELEASED,
        listOf(
            "Reinstalling Bucklog now starts fresh instead of restoring an old copy from your Google backup, " +
                "which could resend outdated changes. Everything is in the family sheet anyway.",
        ),
    ),
    ReleaseNotes(
        12,
        listOf(
            "A small sync status in the top corner of the main screen: green when everything is in the sheet, " +
                "yellow or red when changes wait too long or sync fails. Tap it for details and Sync now.",
        ),
    ),
    ReleaseNotes(
        11,
        listOf(
            "🎁 Gifts: turn on Gift when adding an expense and the others won't see it in the app for 3 months. " +
                "Change the time or turn gifts off in Settings. It's still visible in the Google Sheet itself.",
            "Paying in another currency? The amount now shows its symbol, like $10.99, so a currency left over " +
                "from a trip stands out. Set your default currency in Settings.",
            "The Quick Settings tile now shows the piggy bank.",
        ),
    ),
)

val polishReleaseNotes = listOf(
    ReleaseNotes(
        UNRELEASED,
        listOf(
            "Ponowna instalacja Bucklog zaczyna teraz od zera zamiast przywracać starą kopię z kopii zapasowej Google, " +
                "która mogła ponownie wysłać nieaktualne zmiany. Wszystko i tak jest w arkuszu rodziny.",
        ),
    ),
    ReleaseNotes(
        12,
        listOf(
            "Mały status synchronizacji w górnym rogu ekranu głównego: zielony, gdy wszystko jest w arkuszu, " +
                "żółty lub czerwony, gdy zmiany czekają za długo albo synchronizacja się nie udaje. Dotknij, by zobaczyć szczegóły.",
        ),
    ),
    ReleaseNotes(
        11,
        listOf(
            "🎁 Prezenty: włącz Prezent przy dodawaniu wydatku, a inni nie zobaczą go w aplikacji przez 3 miesiące. " +
                "Czas zmienisz albo prezenty wyłączysz w Ustawieniach. W samym arkuszu Google nadal go widać.",
            "Płacisz w innej walucie? Kwota pokazuje teraz jej symbol, np. $10.99, więc waluta pozostała po " +
                "wyjeździe od razu rzuca się w oczy. Domyślną walutę ustawisz w Ustawieniach.",
            "Kafelek w Szybkich ustawieniach pokazuje teraz świnkę.",
        ),
    ),
)
