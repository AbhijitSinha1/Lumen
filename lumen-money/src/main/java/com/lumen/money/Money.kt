package com.lumen.money

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.em
import com.lumen.theme.LumenTheme
import com.lumen.theme.components.LumenRollingText
import kotlin.math.abs
import kotlin.math.roundToLong

/** What an amount means. Colour is never the only signal: each kind also changes sign, decoration or label. */
enum class AmountKind {
    /** Money out (default). Plain ink, no sign. */
    Debit,
    /** Money in. Success colour and a leading "+". */
    Credit,
    /** Refunded or reversed. Muted, struck through, labelled "Refunded". */
    Reversed,
    /** Between own accounts; not spending. Muted, labelled "Transfer". */
    Transfer,
}

/** Indian rupee formatting from an amount in paise. */
object Inr {
    /** "76,219" and "75" for 7621975. */
    fun parts(paise: Long): Pair<String, String> {
        val a = abs(paise)
        return group(a / 100) to (a % 100).toString().padStart(2, '0')
    }

    /** Indian digit grouping: 7621975 → "76,21,975". */
    fun group(rupees: Long): String {
        val s = rupees.toString()
        if (s.length <= 3) return s
        val head = s.dropLast(3).reversed().chunked(2).joinToString(",").reversed()
        return "$head,${s.takeLast(3)}"
    }

    fun format(paise: Long, dropZeroPaise: Boolean = true): String {
        val (r, p) = parts(paise)
        return if (dropZeroPaise && p == "00") "₹$r" else "₹$r.$p"
    }

    fun fromRupees(rupees: Double): Long = (rupees * 100).roundToLong()

    /** "76219 rupees 75 paise" for screen readers. */
    fun spoken(paise: Long): String {
        val a = abs(paise)
        val p = a % 100
        return "${a / 100} rupees" + if (p != 0L) " $p paise" else ""
    }
}

/**
 * A rupee amount: tabular digits, paise smaller and muted (dropped when zero by default).
 *   LumenAmount(38400)                                   → ₹384
 *   LumenAmount(50000, kind = AmountKind.Credit)         → +₹500, success colour
 *   LumenAmount(12000, kind = AmountKind.Reversed)       → ₹120 struck through, "Refunded"
 */
@Composable
fun LumenAmount(
    paise: Long,
    modifier: Modifier = Modifier,
    kind: AmountKind = AmountKind.Debit,
    style: TextStyle = LumenTheme.numeric.row,
    dropZeroPaise: Boolean = true,
    showKindLabel: Boolean = true,
    label: String? = null,
) {
    val c = LumenTheme.colors
    val main = when (kind) {
        AmountKind.Debit -> c.ink
        AmountKind.Credit -> c.success
        AmountKind.Reversed, AmountKind.Transfer -> c.inkMuted
    }
    val (r, p) = Inr.parts(paise)
    val scale = LumenTheme.numeric.fractionScale
    val text = buildAnnotatedString {
        if (kind == AmountKind.Credit) append("+")
        append("₹")
        append(r)
        if (!(dropZeroPaise && p == "00")) {
            withStyle(SpanStyle(fontSize = scale.em, color = if (kind == AmountKind.Debit) c.inkMuted else main)) { append(".$p") }
        }
    }
    val resolvedLabel = when (kind) {
        AmountKind.Reversed -> label ?: "Refunded"
        AmountKind.Transfer -> label ?: "Transfer"
        else -> label
    }
    val spoken = when (kind) {
        AmountKind.Debit -> Inr.spoken(paise)
        AmountKind.Credit -> "Received ${Inr.spoken(paise)}"
        AmountKind.Reversed -> "${resolvedLabel ?: "Refunded"} ${Inr.spoken(paise)}"
        AmountKind.Transfer -> "${resolvedLabel ?: "Transfer"} ${Inr.spoken(paise)}, not counted as spending"
    }
    Column(modifier.semantics(mergeDescendants = true) { contentDescription = spoken }, horizontalAlignment = Alignment.End) {
        Text(text, style = style.copy(textDecoration = if (kind == AmountKind.Reversed) TextDecoration.LineThrough else null), color = main)
        if (showKindLabel && resolvedLabel != null) Text(resolvedLabel, style = MaterialTheme.typography.labelSmall, color = c.inkMuted)
    }
}

/** A headline rupee total that rolls when it changes (up when it grows, down when it shrinks). */
@Composable
fun LumenRollingAmount(
    paise: Long,
    modifier: Modifier = Modifier,
    style: TextStyle = LumenTheme.numeric.hero,
    color: Color = LumenTheme.colors.ink,
) {
    val previous = remember { mutableLongStateOf(paise) }
    val up = paise >= previous.longValue
    SideEffect { previous.longValue = paise }
    val (r, p) = Inr.parts(paise)
    LumenRollingText("₹$r", modifier, increasing = up, style = style, color = color, suffix = ".$p", spoken = Inr.spoken(paise))
}
