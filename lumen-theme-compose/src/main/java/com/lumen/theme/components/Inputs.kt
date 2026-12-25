@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.lumen.theme.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lumen.theme.LumenTheme
import com.lumen.theme.motion.LumenMotion
import com.lumen.theme.motion.LumenMotionTier

/* ───────────────────────── Choice chips ───────────────────────── */

/**
 * Pick one (or several) answers from a short set: categories, filters, quick replies.
 * Selected chips use the secondary tone, so they don't look like navigation.
 */
@Composable
fun <T> LumenChoiceChips(
    options: List<T>,
    selected: Set<T>,
    onToggle: (T) -> Unit,
    label: (T) -> String,
    modifier: Modifier = Modifier,
) {
    val c = LumenTheme.colors
    FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { o ->
            val on = o in selected
            FilterChip(
                selected = on,
                onClick = { onToggle(o) },
                label = { Text(label(o), style = MaterialTheme.typography.labelLarge) },
                leadingIcon = if (on) { { Icon(Icons.Rounded.Check, null, Modifier.size(FilterChipDefaults.IconSize)) } } else null,
                shape = MaterialTheme.shapes.small,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = c.secondarySoft,
                    selectedLabelColor = c.onSecondarySoft,
                    selectedLeadingIconColor = c.onSecondarySoft,
                    labelColor = c.ink,
                ),
                border = FilterChipDefaults.filterChipBorder(enabled = true, selected = on, borderColor = c.outline),
            )
        }
    }
}

/* ───────────────────────── Liquid segmented control ───────────────────────── */

/**
 * Switch between 2–4 views of the same content: Month / Year, List / Grid.
 * Uses an elastic liquid pill (asymmetric 500f / 380f leading/trailing springs) in
 * [LumenMotionTier.Expressive], crisp [LumenMotion.snappySpring] in [LumenMotionTier.Focused],
 * and instant selection in [LumenMotionTier.Reduced].
 */
@Composable
fun <T> LumenSegmented(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    label: (T) -> String,
    modifier: Modifier = Modifier,
) {
    if (options.isEmpty()) return
    val c = LumenTheme.colors
    val tier = LumenTheme.motionTier
    val shape = RoundedCornerShape(999.dp)
    val innerShape = RoundedCornerShape(999.dp)
    val index = options.indexOf(selected).coerceAtLeast(0)
    var lastIndex by remember { mutableIntStateOf(index) }
    val movingRight = index >= lastIndex
    LaunchedEffect(index) { lastIndex = index }

    BoxWithConstraints(
        modifier
            .height(48.dp)
            .clip(shape)
            .background(c.surfaceRaised, shape)
            .border(1.dp, c.outline, shape)
            .padding(3.dp),
    ) {
        val segWidth = maxWidth / options.size
        val targetLeft = segWidth * index
        val targetRight = targetLeft + segWidth

        val leadSpec = spring<Dp>(dampingRatio = 0.82f, stiffness = 500f)
        val trailSpec = spring<Dp>(dampingRatio = 0.82f, stiffness = 380f)

        val leftSpec = when (tier) {
            LumenMotionTier.Reduced -> snap()
            LumenMotionTier.Focused -> LumenMotion.snappySpring()
            LumenMotionTier.Expressive -> if (movingRight) trailSpec else leadSpec
        }
        val rightSpec = when (tier) {
            LumenMotionTier.Reduced -> snap()
            LumenMotionTier.Focused -> LumenMotion.snappySpring()
            LumenMotionTier.Expressive -> if (movingRight) leadSpec else trailSpec
        }

        val pillLeft by animateDpAsState(targetLeft, animationSpec = leftSpec, label = "segPillLeft")
        val pillRight by animateDpAsState(targetRight, animationSpec = rightSpec, label = "segPillRight")
        val pillWidth = (pillRight - pillLeft).coerceAtLeast(segWidth)

        Box(
            Modifier
                .offset(x = pillLeft)
                .width(pillWidth)
                .fillMaxHeight()
                .background(c.secondarySoft, innerShape),
        )

        Row(Modifier.fillMaxSize().selectableGroup()) {
            options.forEach { o ->
                val active = o == selected
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(innerShape)
                        .selectable(selected = active, onClick = { onSelect(o) }, role = Role.Tab),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        label(o),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (active) c.onSecondarySoft else c.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp),
                    )
                }
            }
        }
    }
}

/* ───────────────────────── Text field ───────────────────────── */

/**
 * Outlined field with helper text, error text (replaces helper, announced by TalkBack),
 * optional clear button, leading icon, placeholder, and IME submit actions.
 */
@Composable
fun LumenTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String? = null,
    modifier: Modifier = Modifier,
    helper: String? = null,
    error: String? = null,
    singleLine: Boolean = true,
    clearable: Boolean = false,
    enabled: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    onDone: (() -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    prefix: String? = null,
    placeholder: String? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    val c = LumenTheme.colors
    val actions = if (keyboardActions == KeyboardActions.Default && onDone != null) {
        KeyboardActions(onDone = { onDone() })
    } else {
        keyboardActions
    }
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        label = label?.let { text -> { Text(text) } },
        placeholder = placeholder?.let { text -> { Text(text) } },
        leadingIcon = leadingIcon,
        supportingText = (error ?: helper)?.let { msg -> { Text(msg) } },
        isError = error != null,
        singleLine = singleLine,
        enabled = enabled,
        keyboardOptions = keyboardOptions,
        keyboardActions = actions,
        visualTransformation = visualTransformation,
        prefix = prefix?.let { p -> { Text(p) } },
        trailingIcon = if (clearable && value.isNotEmpty()) {
            { IconButton({ onValueChange("") }) { Icon(Icons.Rounded.Close, "Clear") } }
        } else null,
        shape = MaterialTheme.shapes.small,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = c.primary,
            unfocusedBorderColor = c.outline,
            errorBorderColor = c.danger,
            focusedLabelColor = c.primary,
            unfocusedContainerColor = c.surfaceRaised,
            focusedContainerColor = c.surfaceRaised,
        ),
    )
}

/* ───────────────────────── Done check ───────────────────────── */

/**
 * Feedback when something is answered or completed: the icon morphs into a check with a playful
 * spring and a light haptic. Collapse the row afterwards with AnimatedVisibility(shrinkVertically)
 * rather than removing it instantly.
 */
@Composable
fun LumenDoneCheck(done: Boolean, modifier: Modifier = Modifier, idle: @Composable () -> Unit) {
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(done) { if (done) haptics.performHapticFeedback(HapticFeedbackType.LongPress) }
    AnimatedContent(
        targetState = done,
        modifier = modifier,
        transitionSpec = {
            (scaleIn(LumenMotion.playfulSpring(), initialScale = 0.4f) + fadeIn(tween(LumenMotion.Short))) togetherWith
                fadeOut(tween(LumenMotion.Short))
        },
        label = "doneCheck",
    ) { isDone ->
        if (isDone) Icon(Icons.Rounded.Check, "Done", tint = LumenTheme.colors.success) else idle()
    }
}
