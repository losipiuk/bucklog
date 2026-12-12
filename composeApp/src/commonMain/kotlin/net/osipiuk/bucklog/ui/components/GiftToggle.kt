package net.osipiuk.bucklog.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import net.osipiuk.bucklog.ui.LocalStrings

/**
 * The 🎁 Gift switch (SPEC §5.8), the same on the Add and Edit screens: the whole row toggles it, and
 * while it's on, [supportingText] says how long the others won't see the entry.
 */
@Composable
fun GiftToggle(checked: Boolean, onCheckedChange: (Boolean) -> Unit, supportingText: String?, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Text(LocalStrings.current.gift, style = MaterialTheme.typography.bodyLarge)
            if (checked && supportingText != null) {
                Text(supportingText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        // The row handles the toggle; the switch only shows the state (so a tap isn't counted twice).
        Switch(checked = checked, onCheckedChange = null)
    }
}
