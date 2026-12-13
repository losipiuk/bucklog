package net.osipiuk.bucklog.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import net.osipiuk.bucklog.data.SyncErrorKind
import net.osipiuk.bucklog.data.SyncHealth
import net.osipiuk.bucklog.data.SyncStatus
import net.osipiuk.bucklog.ui.AppGraph
import net.osipiuk.bucklog.ui.AppIcons
import net.osipiuk.bucklog.ui.LocalExtraColors
import net.osipiuk.bucklog.ui.LocalStrings
import net.osipiuk.bucklog.ui.Strings
import net.osipiuk.bucklog.ui.history.describe
import kotlin.time.Instant

/**
 * The small sync traffic light on the main screen (SPEC §6.9): green when synced or changes were just
 * queued, yellow when they've waited over a minute, red on errors or after ten minutes. Tapping it shows
 * the full status, with the error message, and Sync now.
 */
@Composable
fun SyncIndicator(status: SyncStatus?, now: Instant, graph: AppGraph, modifier: Modifier = Modifier) {
    status ?: return
    val s = LocalStrings.current
    val health = status.health(now)
    val extra = LocalExtraColors.current
    val color = when (health) {
        SyncHealth.SYNCED, SyncHealth.PENDING -> extra.ok
        SyncHealth.SLOW -> extra.warn
        SyncHealth.PROBLEM -> MaterialTheme.colorScheme.error
    }
    var details by remember { mutableStateOf(false) }
    Row(
        modifier.clip(RoundedCornerShape(50)).clickable { details = true }.padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (health == SyncHealth.SYNCED || health == SyncHealth.PENDING) {
            Icon(AppIcons.Check, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
        } else {
            Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        }
        Spacer(Modifier.width(4.dp))
        Text(label(status, health, now, s), style = MaterialTheme.typography.labelSmall, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
    if (details) SyncDetails(status, now, graph, onDismiss = { details = false })
}

/**
 * One short line: "Synced", "2 waiting", "2 waiting · 3 min", or with a problem its reason first (so the
 * ellipsis cuts the least important part): "sign in again · 2 waiting · 15 min".
 */
internal fun label(status: SyncStatus, health: SyncHealth, now: Instant, s: Strings): String {
    if (health == SyncHealth.SYNCED) return s.syncOk
    val waiting = status.waitingFor(now)?.takeIf { it >= SyncStatus.FRESH }
    val parts = buildList {
        if (health == SyncHealth.PROBLEM) problem(status, s)?.let(::add)
        if (status.pendingChanges > 0) add(s.waiting(status.pendingChanges))
        if (waiting != null) add(s.ageShort(waiting.inWholeMinutes))
    }
    return parts.joinToString(" · ").ifEmpty { s.syncOk }
}

private fun problem(status: SyncStatus, s: Strings): String? = when {
    status.warning != null -> s.syncShortWarning
    else -> when (status.errorKind) {
        SyncErrorKind.AUTH -> s.syncShortSignIn
        SyncErrorKind.ACCESS -> s.syncShortAccess
        SyncErrorKind.OFFLINE -> s.syncShortOffline
        SyncErrorKind.OTHER -> s.syncShortError(status.error)
        null -> null
    }
}

@Composable
private fun SyncDetails(status: SyncStatus, now: Instant, graph: AppGraph, onDismiss: () -> Unit) {
    val s = LocalStrings.current
    val scope = rememberCoroutineScope()
    var syncing by remember { mutableStateOf(false) }
    val age = status.waitingFor(now)?.let { s.oldestWaiting(s.ageShort(it.inWholeMinutes)) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.syncTitle) },
        text = { Text(listOfNotNull(status.describe(s), age).joinToString("\n")) },
        confirmButton = {
            TextButton(
                enabled = !syncing,
                onClick = {
                    syncing = true
                    scope.launch {
                        try { graph.sync.sync(force = true) } finally { syncing = false }
                    }
                },
            ) { Text(if (syncing) s.syncing else s.syncNow) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.close) } },
    )
}
