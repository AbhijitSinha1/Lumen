package com.lumen.theme.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.lumen.theme.LumenSpace
import com.lumen.theme.LumenTheme
import com.lumen.theme.motion.LumenMotion
import com.lumen.theme.motion.lumenPressScale

enum class LumenButtonStyle { Filled, Tonal, Outlined, Text, Danger }

/**
 * One button for every style. 48 dp, pill, labelLarge.
 *
 * loading = true: a spinner replaces the icon (or leads the label), the label stays, the button keeps
 * its width and ignores taps, and TalkBack announces "Busy". Use it for "Test & Continue", saves, etc.
 *
 * Note: in dark theme, Filled is jade #5FCBB4 — keep it for small, single primary actions. For large
 * or full-width actions in dark theme prefer Tonal, or LumenExtendedFab.
 */
@Composable
fun LumenButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: LumenButtonStyle = LumenButtonStyle.Filled,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    val interaction = remember { MutableInteractionSource() }
    val m = modifier
        .heightIn(min = LumenSpace.buttonHeight)
        .lumenPressScale(interaction, 0.97f)
        .semantics { if (loading) stateDescription = "Busy" }
    val padding = if (style == LumenButtonStyle.Text) ButtonDefaults.TextButtonContentPadding else ButtonDefaults.ContentPadding
    val click = { if (!loading) onClick() }
    val content: @Composable RowScope.() -> Unit = {
        val showLead = icon != null || loading
        if (showLead) {
            Box(Modifier.size(ButtonDefaults.IconSize), contentAlignment = Alignment.Center) {
                AnimatedContent(
                    targetState = loading,
                    transitionSpec = { fadeIn(tween(LumenMotion.Short)) togetherWith fadeOut(tween(LumenMotion.Short)) },
                    label = "buttonLead",
                ) { busy ->
                    if (busy) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = LocalContentColor.current)
                    else if (icon != null) Icon(icon, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                }
            }
            Spacer(Modifier.width(ButtonDefaults.IconSpacing))
        }
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
    when (style) {
        LumenButtonStyle.Filled -> Button(click, m, enabled, contentPadding = padding, interactionSource = interaction, content = content)
        LumenButtonStyle.Tonal -> FilledTonalButton(click, m, enabled, contentPadding = padding, interactionSource = interaction, content = content)
        LumenButtonStyle.Outlined -> OutlinedButton(click, m, enabled, contentPadding = padding, interactionSource = interaction, content = content)
        LumenButtonStyle.Text -> TextButton(click, m, enabled, contentPadding = padding, interactionSource = interaction, content = content)
        LumenButtonStyle.Danger -> Button(
            click, m, enabled, contentPadding = padding, interactionSource = interaction,
            colors = ButtonDefaults.buttonColors(
                containerColor = LumenTheme.colors.danger,
                contentColor = LumenTheme.colors.onDanger,
            ),
            content = content,
        )
    }
}
