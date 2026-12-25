package com.lumen.theme

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lumen.theme.components.LumenButton
import com.lumen.theme.components.LumenButtonStyle
import com.lumen.theme.components.LumenEmptyState
import com.lumen.theme.components.LumenLinearProgress
import com.lumen.theme.components.LumenListGroup
import com.lumen.theme.components.LumenListRow
import com.lumen.theme.components.LumenRollingText
import com.lumen.theme.components.LumenRowDivider
import com.lumen.theme.components.LumenSectionHeader
import com.lumen.theme.components.LumenTile
import com.lumen.theme.components.LumenTone
import com.lumen.theme.components.monogramOf

/*
 * Catalogue previews: every key component in light, dark and 200 % text. Open this file in Android
 * Studio's split view, or run the :catalog app for the motion.
 */

@Preview(name = "Light", widthDp = 380, showBackground = true)
@Preview(name = "Dark", widthDp = 380, showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "200% text", widthDp = 380, showBackground = true, fontScale = 2f)
annotation class LumenPreviews

@LumenPreviews
@Composable
private fun ButtonsPreview() = Sample {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        LumenButton("Save", {})
        LumenButton("Saving", {}, loading = true)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        LumenButton("Add", {}, style = LumenButtonStyle.Tonal)
        LumenButton("Cancel", {}, style = LumenButtonStyle.Outlined)
        LumenButton("Delete", {}, style = LumenButtonStyle.Danger)
    }
    LumenLinearProgress(0.6f)
}

@LumenPreviews
@Composable
private fun ListPreview() = Sample(pad = false) {
    LumenSectionHeader("Today", trailing = "3 items")
    LumenListGroup {
        listOf("Design review" to "10:00 · Studio", "Lunch with Asha" to "13:00 · Café", "Gym" to "18:30").forEachIndexed { i, (h, s) ->
            if (i > 0) LumenRowDivider()
            LumenListRow(h, supporting = s,
                leading = { LumenTile(tone = LumenTone.series(i), monogram = monogramOf(h)) },
                trailing = { Text("${45 + i * 15} min", style = LumenTheme.numeric.row) })
        }
    }
}

@LumenPreviews
@Composable
private fun FigurePreview() = Sample {
    Text("Steps today", style = androidx.compose.material3.MaterialTheme.typography.labelMedium, color = LumenTheme.colors.inkMuted)
    LumenRollingText("8,412", suffix = " steps")
}

@LumenPreviews
@Composable
private fun LivingMotionReducedPreview() = Sample {
    com.lumen.theme.components.LumenSegmented(listOf("3M", "6M", "1Y"), "6M", {}, { it })
    com.lumen.theme.components.LumenFluidChart(
        points = listOf(100f, 102f, 101.5f, 104f, 106.2f),
        showDots = true,
        livePulse = true,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        LumenButton("Save", {}, state = com.lumen.theme.components.LumenButtonState.Done)
        com.lumen.theme.components.LumenStatusChip("5 OK", com.lumen.theme.components.LumenStatusLevel.Ok)
        com.lumen.theme.components.LumenStatusChip("Offline", com.lumen.theme.components.LumenStatusLevel.Neutral)
    }
}

@LumenPreviews
@Composable
private fun EmptyPreview() = Sample { LumenEmptyState("Nothing here yet", "Items you add show up here.") }

@Composable
private fun Sample(pad: Boolean = true, content: @Composable () -> Unit) {
    LumenTheme(reducedMotion = true) {
        Column(
            Modifier.background(LumenTheme.colors.surface).padding(if (pad) 16.dp else 0.dp).padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) { content() }
    }
}
