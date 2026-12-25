package com.lumen.theme.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DrawerState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lumen.theme.LumenTheme
import com.lumen.theme.motion.LumenMotion
import com.lumen.theme.motion.LumenMotionTier
import com.lumen.theme.motion.motionOrSnap

data class LumenNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector = icon,
    /** Shown as a saffron "needs attention" badge; 0 hides it. */
    val badgeCount: Int = 0,
)

/**
 * Saffron = needs your attention. Pops with a playful spring whenever the count changes.
 * count > 0 shows the number on a saffron fill; [dot] = true shows a small dot with no number, drawn
 * in attention ink so it still reaches 3:1 on light surfaces (saffron alone is 2:1 there).
 */
@Composable
fun LumenAttentionBadge(count: Int, dot: Boolean = false) {
    if (count <= 0 && !dot) return
    val scale = remember { Animatable(1f) }
    val reduced = LumenTheme.reducedMotion
    LaunchedEffect(count, dot) {
        if (!reduced) { scale.snapTo(0.6f); scale.animateTo(1f, LumenMotion.playfulSpring()) }
    }
    if (count <= 0) {
        Badge(
            containerColor = LumenTheme.colors.attentionInk,
            modifier = Modifier.graphicsLayer { scaleX = scale.value; scaleY = scale.value },
        )
        return
    }
    Badge(
        containerColor = LumenTheme.colors.attention,
        contentColor = LumenTheme.colors.onAttention,
        modifier = Modifier.graphicsLayer { scaleX = scale.value; scaleY = scale.value },
    ) { Text(if (count > 99) "99+" else count.toString()) }
}

@Composable
private fun NavIcon(item: LumenNavItem, selected: Boolean) {
    BadgedBox(badge = { LumenAttentionBadge(item.badgeCount) }) {
        Icon(if (selected) item.selectedIcon else item.icon, contentDescription = null)
    }
}

/**
 * Bottom navigation for 3–5 destinations. In [LumenMotionTier.Expressive], the selected pill stretches
 * elastically in the direction of travel using asymmetric leading (500f) and trailing (380f) spring
 * stiffnesses; slides crisply in [LumenMotionTier.Focused]; switches instantly in [LumenMotionTier.Reduced].
 */
@Composable
fun LumenBottomNav(items: List<LumenNavItem>, selectedRoute: String, onSelect: (LumenNavItem) -> Unit) {
    val c = LumenTheme.colors
    val tier = LumenTheme.motionTier
    Column(Modifier.background(c.surfaceRaised).windowInsetsPadding(WindowInsets.navigationBars)) {
        HorizontalDivider(color = c.line)
        BoxWithConstraints(Modifier.fillMaxWidth().height(80.dp)) {
            val itemWidth = maxWidth / items.size.coerceAtLeast(1)
            val index = items.indexOfFirst { it.route == selectedRoute }.coerceAtLeast(0)
            var lastIndex by remember { mutableIntStateOf(index) }
            val movingRight = index >= lastIndex
            LaunchedEffect(index) { lastIndex = index }

            val targetLeft = itemWidth * index + (itemWidth - 64.dp) / 2
            val targetRight = targetLeft + 64.dp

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

            val pillLeft by animateDpAsState(targetLeft, animationSpec = leftSpec, label = "navPillLeft")
            val pillRight by animateDpAsState(targetRight, animationSpec = rightSpec, label = "navPillRight")
            val pillWidth = (pillRight - pillLeft).coerceAtLeast(64.dp)

            Box(Modifier.offset(x = pillLeft, y = 12.dp).size(pillWidth, 32.dp).background(c.primarySoft, CircleShape))
            Row(Modifier.fillMaxWidth().fillMaxHeight().selectableGroup()) {
                items.forEach { item ->
                    val selected = item.route == selectedRoute
                    Column(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .selectable(
                                selected = selected,
                                onClick = { onSelect(item) },
                                role = Role.Tab,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(bounded = false, radius = 32.dp),
                            )
                            .padding(top = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(Modifier.size(64.dp, 32.dp), contentAlignment = Alignment.Center) {
                            androidx.compose.runtime.CompositionLocalProvider(
                                androidx.compose.material3.LocalContentColor provides if (selected) c.onPrimarySoft else c.inkMuted,
                            ) { NavIcon(item, selected) }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(item.label, style = MaterialTheme.typography.labelMedium, color = if (selected) c.ink else c.inkMuted)
                    }
                }
            }
        }
    }
}

/** Navigation rail for landscape / tablets (≥600 dp wide). Brand mark goes in [header]. */
@Composable
fun LumenNavRail(
    items: List<LumenNavItem>,
    selectedRoute: String,
    onSelect: (LumenNavItem) -> Unit,
    header: @Composable ColumnScope.() -> Unit = {},
) {
    val c = LumenTheme.colors
    Row {
        NavigationRail(containerColor = c.surfaceRaised, header = header) {
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items.forEach { item ->
                    val selected = item.route == selectedRoute
                    NavigationRailItem(
                        selected = selected,
                        onClick = { onSelect(item) },
                        icon = { NavIcon(item, selected) },
                        label = { Text(item.label, style = MaterialTheme.typography.labelMedium) },
                        colors = NavigationRailItemDefaults.colors(
                            indicatorColor = c.primarySoft,
                            selectedIconColor = c.onPrimarySoft,
                            selectedTextColor = c.ink,
                            unselectedIconColor = c.inkMuted,
                            unselectedTextColor = c.inkMuted,
                        ),
                    )
                }
            }
        }
        VerticalDivider(color = c.line)
    }
}

/**
 * Persistent drawer for large windows (≥ LumenSpace.breakpointLarge, e.g. a 1280 px desktop or a
 * tablet in landscape): always visible, 240 dp, same item styling as the rail and modal drawer.
 */
@Composable
fun LumenPermanentNavDrawer(
    items: List<LumenNavItem>,
    selectedRoute: String,
    onSelect: (LumenNavItem) -> Unit,
    header: @Composable ColumnScope.() -> Unit = {},
    footer: @Composable ColumnScope.() -> Unit = {},
    content: @Composable () -> Unit,
) {
    val c = LumenTheme.colors
    androidx.compose.material3.PermanentNavigationDrawer(
        drawerContent = {
            androidx.compose.material3.PermanentDrawerSheet(Modifier.width(240.dp), drawerContainerColor = c.surfaceRaised) {
                header()
                items.forEach { item ->
                    NavigationDrawerItem(
                        label = { Text(item.label, style = MaterialTheme.typography.labelLarge) },
                        selected = item.route == selectedRoute,
                        onClick = { onSelect(item) },
                        icon = { Icon(item.icon, null) },
                        badge = { LumenAttentionBadge(item.badgeCount) },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = c.primarySoft, selectedTextColor = c.onPrimarySoft, selectedIconColor = c.onPrimarySoft,
                            unselectedTextColor = c.inkMuted, unselectedIconColor = c.inkMuted, unselectedContainerColor = c.surfaceRaised,
                        ),
                    )
                }
                Spacer(Modifier.weight(1f))
                footer()
            }
        },
        content = content,
    )
}

/** Modal hamburger drawer (unchanged API from 1.x; predictive back is handled by Material). */
@Composable
fun LumenNavDrawer(
    drawerState: DrawerState,
    items: List<LumenNavItem>,
    selectedRoute: String,
    onSelect: (LumenNavItem) -> Unit,
    header: @Composable ColumnScope.() -> Unit = {},
    footer: @Composable ColumnScope.() -> Unit = {},
    content: @Composable () -> Unit,
) {
    val c = LumenTheme.colors
    ModalNavigationDrawer(
        drawerState = drawerState,
        scrimColor = c.scrim,
        drawerContent = {
            ModalDrawerSheet(modifier = Modifier.width(300.dp), drawerContainerColor = c.surfaceOverlay) {
                header()
                items.forEach { item ->
                    NavigationDrawerItem(
                        label = { Text(item.label, style = MaterialTheme.typography.labelLarge) },
                        selected = item.route == selectedRoute,
                        onClick = { onSelect(item) },
                        icon = { Icon(item.icon, null) },
                        badge = { LumenAttentionBadge(item.badgeCount) },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = c.primarySoft,
                            selectedTextColor = c.onPrimarySoft,
                            selectedIconColor = c.onPrimarySoft,
                            unselectedTextColor = c.inkMuted,
                            unselectedIconColor = c.inkMuted,
                        ),
                    )
                }
                Spacer(Modifier.weight(1f))
                footer()
            }
        },
        content = content,
    )
}
