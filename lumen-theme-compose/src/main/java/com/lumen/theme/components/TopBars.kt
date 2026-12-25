@file:OptIn(ExperimentalMaterial3Api::class)

package com.lumen.theme.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lumen.theme.LumenTheme

enum class LumenNavIcon { None, Menu, Back }

@Composable
private fun NavButton(navIcon: LumenNavIcon, onNavClick: () -> Unit) {
    when (navIcon) {
        LumenNavIcon.Menu -> IconButton(onNavClick) { Icon(Icons.Rounded.Menu, "Open navigation") }
        LumenNavIcon.Back -> IconButton(onNavClick) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back") }
        LumenNavIcon.None -> Unit
    }
}

/**
 * Standard top bar. The title names the current screen ("Ledger", "Review"), never the app.
 * 2.0: at rest it sits on the page colour; as content scrolls under it, it fades to the raised tone
 * and shows a hairline. Pass a scrollBehavior (pinnedScrollBehavior or enterAlways) for that to work.
 */
@Composable
fun LumenTopBar(
    title: String,
    navIcon: LumenNavIcon = LumenNavIcon.None,
    onNavClick: () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    scrollBehavior: TopAppBarScrollBehavior? = null,
    large: Boolean = false,
) {
    val c = LumenTheme.colors
    val overlap = scrollBehavior?.state?.overlappedFraction ?: 0f
    val collapsed = scrollBehavior?.state?.collapsedFraction ?: 0f
    val hairline = if (large) collapsed else if (overlap > 0.01f) 1f else 0f
    Column {
        if (large) {
            LargeTopAppBar(
                title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = { NavButton(navIcon, onNavClick) }, actions = actions,
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.largeTopAppBarColors(containerColor = c.surface, scrolledContainerColor = c.surfaceRaised),
            )
        } else {
            TopAppBar(
                title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.semantics { heading() }) },
                navigationIcon = { NavButton(navIcon, onNavClick) }, actions = actions,
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(containerColor = c.surface, scrolledContainerColor = c.surfaceRaised),
            )
        }
        HorizontalDivider(color = c.line.copy(alpha = hairline))
    }
}

/**
 * Collapsing header for a screen led by one figure (a total, a streak, a balance, a score).
 * Expanded: [label], [value], an optional [supporting] line (a fair comparison such as
 * "₹8,200 more than by 24 Nov" or "3 more than last week") and an optional [header] row (e.g. a period switcher).
 * Make the value tappable (wrap it in a clickable) when it can explain itself in a sheet. As content scrolls,
 * it shrinks into a 64 dp bar that keeps [collapsedValue] visible beside the screen title, so the
 * context never scrolls away.
 *
 * val sb = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
 * Scaffold(Modifier.nestedScroll(sb.nestedScrollConnection), topBar = {
 *     LumenCollapsingHeader("Ledger", "Spent this month", scrollBehavior = sb,
 *         value = { LumenRollingText("₹76,219", suffix = ".75") },
 *         collapsedValue = { Text("₹76,219", style = LumenTheme.numeric.row) })
 * })
 */
@Composable
fun LumenCollapsingHeader(
    title: String,
    label: String,
    scrollBehavior: TopAppBarScrollBehavior,
    value: @Composable () -> Unit,
    collapsedValue: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    navIcon: LumenNavIcon = LumenNavIcon.None,
    onNavClick: () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    expandedHeight: Dp = 196.dp,
    supporting: String? = null,
    header: @Composable ColumnScope.() -> Unit = {},
) {
    val c = LumenTheme.colors
    val density = LocalDensity.current
    val collapsedPx = with(density) { 64.dp.toPx() }
    val expandedPx = with(density) { (expandedHeight + if (supporting != null) 20.dp else 0.dp).toPx() }
    val state = scrollBehavior.state
    SideEffect {
        val limit = collapsedPx - expandedPx
        if (state.heightOffsetLimit != limit) state.heightOffsetLimit = limit
    }
    val f = state.collapsedFraction
    val heightDp = with(density) { (expandedPx + state.heightOffset).toDp() }

    Column(
        modifier
            .background(lerp(c.surface, c.surfaceRaised, f))
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        Box(Modifier.fillMaxWidth().height(heightDp).clipToBounds()) {
            Column(
                Modifier
                    .padding(top = 64.dp, start = 16.dp, end = 16.dp)
                    .graphicsLayer {
                        alpha = (1f - f * 1.6f).coerceIn(0f, 1f)
                        translationY = state.heightOffset * 0.35f
                    },
            ) {
                Text(label, style = MaterialTheme.typography.labelMedium, color = c.inkMuted)
                value()
                if (supporting != null) Text(supporting, style = MaterialTheme.typography.bodySmall, color = c.inkMuted)
                Spacer(Modifier.height(4.dp))
                header()
            }
            Row(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                NavButton(navIcon, onNavClick)
                if (navIcon == LumenNavIcon.None) Spacer(Modifier.width(12.dp))
                Box(Modifier.weight(1f)) {
                    Text(
                        title, style = MaterialTheme.typography.titleLarge, color = c.ink,
                        modifier = Modifier.semantics { heading() }.graphicsLayer { alpha = (1f - f * 2f).coerceIn(0f, 1f) },
                    )
                    Row(
                        Modifier.graphicsLayer { alpha = ((f - 0.5f) * 2f).coerceIn(0f, 1f) },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("$title · ", style = MaterialTheme.typography.titleMedium, color = c.inkMuted)
                        collapsedValue()
                    }
                }
                actions()
            }
        }
        HorizontalDivider(color = c.line.copy(alpha = f))
    }
}
