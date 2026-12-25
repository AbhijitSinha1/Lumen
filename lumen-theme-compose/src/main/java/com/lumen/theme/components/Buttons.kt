package com.lumen.theme.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.snap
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
import com.lumen.theme.motion.LumenMotionTier
import com.lumen.theme.motion.lumenPressScale

enum class LumenButtonStyle { Filled, Tonal, Outlined, Text, Danger }

/** Multi-stage CTA state (2.4 Living Motion): morphs smoothly from label to spinner to check. */
enum class LumenButtonState { Idle, Loading, Done }

/**
 * One button for every style. 48 dp, pill, labelLarge.
 *
 * Pass [state] ([LumenButtonState.Idle], [LumenButtonState.Loading], [LumenButtonState.Done]) for
 * multi-stage morphing CTAs, or use [loading] = true for backward-compatible busy buttons.
 * Uses [Modifier.animateContentSize] with [LumenMotion.snappySpring] to transition smoothly.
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
    state: LumenButtonState = if (loading) LumenButtonState.Loading else LumenButtonState.Idle,
) {
    val interaction = remember { MutableInteractionSource() }
    val reduced = LumenTheme.motionTier == LumenMotionTier.Reduced
    val isBusy = state == LumenButtonState.Loading
    val isDone = state == LumenButtonState.Done
    val m = modifier
        .heightIn(min = LumenSpace.buttonHeight)
        .lumenPressScale(interaction, 0.97f)
        .animateContentSize(animationSpec = if (reduced) snap() else LumenMotion.snappySpring())
        .semantics {
            when (state) {
                LumenButtonState.Loading -> stateDescription = "Busy"
                LumenButtonState.Done -> stateDescription = "Done"
                LumenButtonState.Idle -> Unit
            }
        }
    val padding = if (style == LumenButtonStyle.Text) ButtonDefaults.TextButtonContentPadding else ButtonDefaults.ContentPadding
    val click = { if (!isBusy && !isDone) onClick() }
    val content: @Composable RowScope.() -> Unit = {
        val showLead = icon != null || isBusy || isDone
        if (showLead) {
            Box(Modifier.size(ButtonDefaults.IconSize), contentAlignment = Alignment.Center) {
                AnimatedContent(
                    targetState = state,
                    transitionSpec = { fadeIn(tween(LumenMotion.Short)) togetherWith fadeOut(tween(LumenMotion.Short)) },
                    label = "buttonLead",
                ) { s ->
                    when (s) {
                        LumenButtonState.Loading -> CircularProgressIndicator(
                            Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = LocalContentColor.current,
                        )
                        LumenButtonState.Done -> LumenDoneCheck(done = true, modifier = Modifier.size(ButtonDefaults.IconSize)) {}
                        LumenButtonState.Idle -> if (icon != null) Icon(icon, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                    }
                }
            }
            if (!isDone) Spacer(Modifier.width(ButtonDefaults.IconSpacing))
        }
        if (!isDone) {
            Text(text, style = MaterialTheme.typography.labelLarge)
        }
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
