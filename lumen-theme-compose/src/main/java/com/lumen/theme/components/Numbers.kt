package com.lumen.theme.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.lumen.theme.LumenTheme
import com.lumen.theme.motion.LumenMotion

/**
 * A figure that moves when it changes. Characters that changed roll vertically (columns keyed from the
 * right, small stagger, ≈400 ms total); characters that stayed put don't move. Under reduced motion it
 * cross-fades. Works for any formatted value: "₹76,219", "1,204", "12:30", "87%".
 *
 * @param increasing direction of the roll (true: new digits come up from below). Pass
 *   `newValue >= oldValue` from your state.
 * @param suffix optional de-emphasised tail drawn at [LumenNumericStyles.fractionScale] in muted ink,
 *   e.g. ".75" or " steps". It doesn't roll.
 * @param spoken screen-reader text if [text] reads badly aloud.
 */
@Composable
fun LumenRollingText(
    text: String,
    modifier: Modifier = Modifier,
    increasing: Boolean = true,
    style: TextStyle = LumenTheme.numeric.hero,
    color: Color = LumenTheme.colors.ink,
    suffix: String? = null,
    spoken: String = text + (suffix ?: ""),
) {
    val reduced = LumenTheme.reducedMotion
    val cols = text.toList()
    Row(modifier.semantics { contentDescription = spoken }, verticalAlignment = Alignment.Bottom) {
        cols.forEachIndexed { i, ch ->
            val fromRight = cols.size - i
            key(fromRight) {
                AnimatedContent(
                    targetState = ch,
                    transitionSpec = { rollSpec(increasing, reduced, fromRight) },
                    label = "rollingChar",
                ) { c -> Text(c.toString(), style = style, color = color) }
            }
        }
        if (suffix != null) {
            Text(
                suffix,
                style = style.copy(fontSize = style.fontSize * LumenTheme.numeric.fractionScale),
                color = LumenTheme.colors.inkMuted,
                modifier = Modifier.padding(bottom = 3.dp),
            )
        }
    }
}

private fun rollSpec(up: Boolean, reduced: Boolean, fromRight: Int): ContentTransform {
    if (reduced) return fadeIn(tween(LumenMotion.Short)) togetherWith fadeOut(tween(LumenMotion.Short))
    val delay = (fromRight * 18).coerceAtMost(120)
    val dur = LumenMotion.NumberRoll - delay
    val dir = if (up) 1 else -1
    return ContentTransform(
        slideInVertically(tween(dur, delay, LumenMotion.EmphasizedDecelerate)) { h -> dir * h } + fadeIn(tween(dur / 2, delay)),
        slideOutVertically(tween(dur, delay, LumenMotion.EmphasizedAccelerate)) { h -> -dir * h } + fadeOut(tween(dur / 2, delay)),
        sizeTransform = SizeTransform(clip = true),
    )
}
