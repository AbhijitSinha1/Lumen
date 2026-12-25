package com.lumen.theme.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.lumen.theme.LumenTheme

data class LumenMenuItem(
    val label: String,
    val icon: ImageVector? = null,
    val destructive: Boolean = false,
    val enabled: Boolean = true,
    val dividerBefore: Boolean = false,
    val onClick: () -> Unit,
)

/** Items for a LumenMenu, shared by the ⋮ overflow button and long-press quick actions. */
@Composable
fun LumenMenu(expanded: Boolean, onDismiss: () -> Unit, items: List<LumenMenuItem>) {
    val c = LumenTheme.colors
    DropdownMenu(expanded = expanded, onDismissRequest = onDismiss, containerColor = c.surfaceOverlay, shape = MaterialTheme.shapes.small) {
        items.forEach { item ->
            if (item.dividerBefore) HorizontalDivider(Modifier.padding(vertical = 8.dp), color = c.line)
            DropdownMenuItem(
                text = { Text(item.label, style = MaterialTheme.typography.bodyMedium) },
                onClick = { onDismiss(); item.onClick() },
                enabled = item.enabled,
                leadingIcon = item.icon?.let { { Icon(it, null) } },
                colors = MenuDefaults.itemColors(
                    textColor = if (item.destructive) c.danger else c.ink,
                    leadingIconColor = if (item.destructive) c.danger else c.inkMuted,
                ),
            )
        }
    }
}

/** The ⋮ overflow button with its menu. Put it in a top bar's actions. */
@Composable
fun LumenOverflowMenu(items: List<LumenMenuItem>) {
    var open by remember { mutableStateOf(false) }
    Box {
        IconButton({ open = true }) { Icon(Icons.Rounded.MoreVert, "More options") }
        LumenMenu(open, { open = false }, items)
    }
}
