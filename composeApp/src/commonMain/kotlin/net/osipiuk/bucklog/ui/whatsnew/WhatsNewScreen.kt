package net.osipiuk.bucklog.ui.whatsnew

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import net.osipiuk.bucklog.domain.ReleaseNotes
import net.osipiuk.bucklog.ui.LocalStrings

/**
 * Full-screen "What's new" after an update (SPEC §5.9): the items of [releases], newest first. Drawn over
 * the app (not as a dialog, which would dim the system bars); the caller routes Back to [onDismiss].
 */
@Composable
fun WhatsNewScreen(releases: List<ReleaseNotes>, versionName: String, onDismiss: () -> Unit) {
    val s = LocalStrings.current
    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 24.dp)) {
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(top = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(s.whatsNewTitle, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                Text(s.whatsNewVersion(versionName), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                releases.flatMap { it.items }.forEach { item ->
                    Row {
                        Text("•", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.width(20.dp))
                        Text(item, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
            Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp).height(56.dp)) {
                Text(s.gotIt, style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}
