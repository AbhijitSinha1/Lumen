@file:OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)

package com.lumen.theme.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lumen.theme.LumenTheme
import com.lumen.theme.motion.LumenMotion
import kotlinx.coroutines.delay

/**
 * A quick question about one item, answered in ONE tap. Use it wherever an app needs the person to
 * classify, confirm or match things (tag a contact, confirm a match, pick a reason).
 *
 * - Tapping an answer saves it immediately: check morph + light haptic, then the card collapses
 *   (no separate Save button).
 * - [suggested] pre-highlights the app's best guess; pass the guess as the [question]
 *   ("Looks like rent?"). Swipe right accepts the suggestion, swipe left skips (both with the same
 *   feedback); both are also TalkBack actions.
 * - [context] is the line that makes the question answerable ("4 payments · ₹12,000 · around the 5th").
 * - [answerNote] can explain the consequence of an answer ("Family: not counted as spending").
 * Offer Undo through the snackbar from your onAnswer/onSkip handlers.
 */
@Composable
fun <T> LumenQuestionCard(
    title: String,
    question: String,
    answers: List<T>,
    label: (T) -> String,
    onAnswer: (T) -> Unit,
    onSkip: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    context: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    suggested: T? = null,
    answerNote: ((T) -> String?)? = null,
    skipLabel: String = "Skip",
    resetKey: Any? = null,
) {
    val c = LumenTheme.colors
    val haptics = LocalHapticFeedback.current
    val reduced = LumenTheme.reducedMotion
    var answered by remember(resetKey) { mutableStateOf<T?>(null) }
    var gone by remember(resetKey) { mutableStateOf(false) }

    fun answer(a: T) { if (answered == null) { answered = a; haptics.performHapticFeedback(HapticFeedbackType.LongPress) } }
    fun skip() { if (answered == null && onSkip != null) { gone = true; onSkip() } }

    LaunchedEffect(answered, resetKey) {
        val a = answered ?: return@LaunchedEffect
        delay(if (reduced) 0L else 450L) // let the check register before collapsing
        gone = true
        onAnswer(a)
    }

    val swipe = rememberSwipeToDismissBoxState(
        confirmValueChange = { v ->
            when (v) {
                SwipeToDismissBoxValue.StartToEnd -> suggested?.let { answer(it) }
                SwipeToDismissBoxValue.EndToStart -> skip()
                SwipeToDismissBoxValue.Settled -> Unit
            }
            false
        },
        positionalThreshold = { it * 0.35f },
    )

    LaunchedEffect(swipe.targetValue) {
        if (swipe.targetValue != SwipeToDismissBoxValue.Settled) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    AnimatedVisibility(
        visible = !gone,
        exit = shrinkVertically(tween(LumenMotion.Medium, 0, LumenMotion.EmphasizedAccelerate)) + fadeOut(tween(LumenMotion.Short)),
    ) {
        SwipeToDismissBox(
            state = swipe,
            enableDismissFromStartToEnd = suggested != null,
            enableDismissFromEndToStart = onSkip != null,
            backgroundContent = {
                val dir = swipe.dismissDirection
                if (dir != SwipeToDismissBoxValue.Settled) {
                    val isAccept = dir == SwipeToDismissBoxValue.StartToEnd
                    val bg = if (isAccept) c.successSoft else c.secondarySoft
                    val fg = if (isAccept) c.onSuccessSoft else c.onSecondarySoft
                    val armed = swipe.targetValue != SwipeToDismissBoxValue.Settled
                    val frac = (swipe.progress * 2.5f).coerceIn(0f, 1f)
                    val tier = LumenTheme.motionTier
                    val bloom by androidx.compose.animation.core.animateFloatAsState(
                        if (tier == com.lumen.theme.motion.LumenMotionTier.Expressive && armed) 1f else 0f,
                        LumenMotion.spatialSpring(),
                        label = "qBloom",
                    )
                    androidx.compose.foundation.layout.Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .background(bg.copy(alpha = frac * 0.65f), RoundedCornerShape(16.dp)),
                    ) {
                        androidx.compose.foundation.Canvas(Modifier.matchParentSize()) {
                            if (bloom > 0.01f) {
                                val ox = if (isAccept) 36.dp.toPx() else size.width - 36.dp.toPx()
                                drawCircle(bg, size.width * bloom, androidx.compose.ui.geometry.Offset(ox, size.height / 2f))
                            }
                        }
                        Row(
                            Modifier.fillMaxWidth().padding(24.dp),
                            horizontalArrangement = if (isAccept) Arrangement.Start else Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                if (isAccept) suggested?.let { "Accept ${label(it)}" } ?: "" else skipLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = fg.copy(alpha = frac),
                            )
                        }
                    }
                }
            },
            modifier = modifier.semantics {
                customActions = listOfNotNull(
                    suggested?.let { s -> CustomAccessibilityAction("Answer ${label(s)}") { answer(s); true } },
                    onSkip?.let { CustomAccessibilityAction(skipLabel) { skip(); true } },
                )
            },
        ) {
            val e = LumenTheme.elevation.level1
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .background(e.color, RoundedCornerShape(16.dp))
                    .then(if (e.border != null) Modifier.border(e.border, RoundedCornerShape(16.dp)) else Modifier)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    leading?.invoke()
                    Column(Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.titleMedium, color = c.ink)
                        if (context != null) Text(context, style = MaterialTheme.typography.bodySmall, color = c.inkMuted)
                    }
                    trailing?.invoke()
                }
                Text(question, style = MaterialTheme.typography.bodyMedium, color = c.ink)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    answers.forEach { a ->
                        val isDone = answered == a
                        val isSuggested = answered == null && a == suggested
                        FilterChip(
                            selected = isDone || isSuggested,
                            onClick = { answer(a) },
                            label = { Text(label(a), style = MaterialTheme.typography.labelLarge) },
                            leadingIcon = if (isDone) {
                                { LumenDoneCheck(true, Modifier.size(FilterChipDefaults.IconSize)) {} }
                            } else null,
                            shape = MaterialTheme.shapes.small,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (isDone) c.primarySoft else c.secondarySoft,
                                selectedLabelColor = if (isDone) c.onPrimarySoft else c.onSecondarySoft,
                                labelColor = c.ink,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true, selected = isDone || isSuggested, borderColor = c.outline,
                                selectedBorderColor = if (isSuggested) c.primary else c.outline,
                                selectedBorderWidth = if (isSuggested) 1.5.dp else 1.dp,
                            ),
                        )
                    }
                }
                val note = (answered ?: suggested)?.let { answerNote?.invoke(it) }
                if (note != null) Text(note, style = MaterialTheme.typography.bodySmall, color = c.inkMuted)
                if (onSkip != null) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        LumenButton(skipLabel, { skip() }, style = LumenButtonStyle.Text, enabled = answered == null)
                    }
                }
            }
        }
    }
}

