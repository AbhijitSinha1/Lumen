@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.lumen.theme.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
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
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.lumen.theme.LumenTheme
import com.lumen.theme.motion.LumenMotion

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

/* ───────────────────────── Segmented control ───────────────────────── */

/** Switch between 2–4 views of the same content: Month / Year, List / Grid. */
@Composable
fun <T> LumenSegmented(options: List<T>, selected: T, onSelect: (T) -> Unit, label: (T) -> String, modifier: Modifier = Modifier) {
    val c = LumenTheme.colors
    SingleChoiceSegmentedButtonRow(modifier) {
        options.forEachIndexed { i, o ->
            SegmentedButton(
                selected = o == selected,
                onClick = { onSelect(o) },
                shape = SegmentedButtonDefaults.itemShape(i, options.size),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = c.secondarySoft,
                    activeContentColor = c.onSecondarySoft,
                    activeBorderColor = c.outline,
                    inactiveBorderColor = c.outline,
                    inactiveContentColor = c.ink,
                ),
                label = { Text(label(o), style = MaterialTheme.typography.labelLarge) },
            )
        }
    }
}

/* ───────────────────────── Text field ───────────────────────── */

/**
 * Outlined field with helper text, error text (replaces helper, announced by TalkBack) and an
 * optional clear button.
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
