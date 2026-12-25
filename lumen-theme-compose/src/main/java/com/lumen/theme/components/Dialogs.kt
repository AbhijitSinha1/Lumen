package com.lumen.theme.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/* ───────── Progress ───────── */

/** progress = null → indeterminate. Otherwise 0f..1f. */
@Composable
fun LumenLinearProgress(progress: Float?, modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.primary
    val track = MaterialTheme.colorScheme.primaryContainer
    if (progress == null) LinearProgressIndicator(modifier, color = color, trackColor = track, strokeCap = StrokeCap.Round)
    else LinearProgressIndicator(
        progress = { progress.coerceIn(0f, 1f) }, modifier = modifier,
        color = color, trackColor = track, strokeCap = StrokeCap.Round,
    )
}

@Composable
fun LumenCircularProgress(progress: Float?, modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.primary
    val track = MaterialTheme.colorScheme.primaryContainer
    if (progress == null) CircularProgressIndicator(modifier, color = color, strokeWidth = 4.dp, trackColor = track, strokeCap = StrokeCap.Round)
    else CircularProgressIndicator(
        progress = { progress.coerceIn(0f, 1f) }, modifier = modifier,
        color = color, strokeWidth = 4.dp, trackColor = track, strokeCap = StrokeCap.Round,
    )
}

/* ───────── Dialogs (keep for confirmations; entry details use LumenBottomSheet) ───────── */

@Composable
fun LumenInfoDialog(
    title: String,
    message: String,
    buttonText: String = "Got it",
    onDismiss: () -> Unit,
    icon: ImageVector? = null,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = icon?.let { { Icon(it, contentDescription = null, tint = MaterialTheme.colorScheme.primary) } },
        title = { Text(title, textAlign = TextAlign.Center) },
        text = { Text(message, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant) },
        confirmButton = { LumenButton(buttonText, onDismiss) },
    )
}

@Composable
fun LumenConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    dismissText: String = "Cancel",
    destructive: Boolean = false,
    loading: Boolean = false,
) {
    AlertDialog(
        onDismissRequest = { if (!loading) onDismiss() },
        title = { Text(title) },
        text = { Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant) },
        dismissButton = { LumenButton(dismissText, onDismiss, style = LumenButtonStyle.Text, enabled = !loading) },
        confirmButton = {
            LumenButton(
                confirmText, onConfirm, loading = loading,
                style = if (destructive) LumenButtonStyle.Danger else LumenButtonStyle.Filled,
            )
        },
    )
}
