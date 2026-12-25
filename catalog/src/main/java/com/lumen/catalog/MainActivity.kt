@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)

package com.lumen.catalog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.automirrored.rounded.Label
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.LocalTaxi
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.lumen.money.AmountKind
import com.lumen.money.Inr
import com.lumen.money.LumenAmount
import com.lumen.money.LumenRollingAmount
import com.lumen.theme.LumenSpace
import com.lumen.theme.LumenTheme
import com.lumen.theme.components.*
import com.lumen.theme.motion.LumenFadeThrough
import com.lumen.theme.motion.LumenSharedAxisX
import com.lumen.theme.motion.lumenEnter
import com.lumen.theme.motion.lumenNewHighlight
import com.lumen.theme.motion.lumenSwipeBetween
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { LumenTheme { CatalogApp() } }
    }
}

private val tabs = listOf(
    LumenNavItem("components", "Components", Icons.Outlined.Palette, Icons.Rounded.Palette),
    LumenNavItem("list", "List demo", Icons.Outlined.Inbox, Icons.Rounded.Inbox, badgeCount = 2),
    LumenNavItem("empty", "Empty", Icons.Outlined.Category, Icons.Rounded.Category),
)

@Composable
fun CatalogApp() {
    var route by remember { mutableStateOf("components") }
    val wide = LocalConfiguration.current.screenWidthDp >= 600
    Row(Modifier.fillMaxSize()) {
        if (wide) LumenNavRail(tabs, route, { route = it.route })
        Column(Modifier.weight(1f)) {
            Box(Modifier.weight(1f)) {
                LumenFadeThrough(route) { r ->
                    when (r) {
                        "components" -> ComponentsScreen()
                        "list" -> ListDemoScreen()
                        else -> EmptyScreen()
                    }
                }
            }
            if (!wide) LumenBottomNav(tabs, route) { route = it.route }
        }
    }
}

/* ───────────────────────── Components gallery ───────────────────────── */

@Composable
private fun ComponentsScreen() {
    val sb = TopAppBarDefaults.pinnedScrollBehavior()
    var loading by remember { mutableStateOf(false) }
    var chips by remember { mutableStateOf(setOf("Food")) }
    var view by remember { mutableStateOf("Month") }
    var name by remember { mutableStateOf("") }
    var sheet by remember { mutableStateOf(false) }
    var confirm by remember { mutableStateOf(false) }
    var banner by remember { mutableStateOf(false) }
    var done by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Scaffold(
        Modifier.nestedScroll(sb.nestedScrollConnection),
        topBar = {
            Column {
                LumenTopBar("Components", scrollBehavior = sb, actions = {
                    LumenOverflowMenu(listOf(LumenMenuItem("About Lumen") {}, LumenMenuItem("Reset", destructive = true, dividerBefore = true) {}))
                })
                LumenProgressBanner(banner, "Syncing · 40 of 215", 40f / 215f)
            }
        },
    ) { pad ->
        Column(
            Modifier.padding(pad).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("Buttons", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LumenButton("Save", { scope.launch { loading = true; delay(1500); loading = false } }, loading = loading)
                LumenButton("Add", {}, style = LumenButtonStyle.Tonal, icon = Icons.Rounded.Add)
                LumenButton("Cancel", {}, style = LumenButtonStyle.Outlined)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LumenButton("Delete", { confirm = true }, style = LumenButtonStyle.Danger)
                LumenButton("Open sheet", { sheet = true }, style = LumenButtonStyle.Text)
                LumenButton(if (banner) "Hide banner" else "Show banner", { banner = !banner }, style = LumenButtonStyle.Text)
            }

            Text("Choice chips and segmented control", style = MaterialTheme.typography.titleMedium)
            LumenChoiceChips(listOf("Food", "Rent", "Family", "Travel", "Shopping"), chips,
                { o -> chips = if (o in chips) chips - o else chips + o }, { it })
            LumenSegmented(listOf("Week", "Month", "Year"), view, { view = it }, { it })

            Text("Text field", style = MaterialTheme.typography.titleMedium)
            LumenTextField(name, { name = it }, "Name", Modifier.fillMaxWidth(), helper = "As it appears on messages",
                error = if (name.length > 20) "Keep it under 20 characters" else null, clearable = true)

            Text("Progress", style = MaterialTheme.typography.titleMedium)
            LumenLinearProgress(0.64f, Modifier.fillMaxWidth())
            LumenLinearProgress(null, Modifier.fillMaxWidth())

            Text("Tones and tiles", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LumenTone.entries.forEach { t -> LumenTile(tone = t, monogram = t.name.take(1)) }
            }

            Text("Done check", style = MaterialTheme.typography.titleMedium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                LumenDoneCheck(done) { Icon(Icons.AutoMirrored.Rounded.Label, null) }
                LumenButton(if (done) "Undo" else "Mark done", { done = !done }, style = LumenButtonStyle.Text)
            }

            Text("Question card (one tap answers)", style = MaterialTheme.typography.titleMedium)
            LumenQuestionCard(
                title = "Aarav M.", context = "4 payments · ₹12,000 · around the 5th each month",
                question = "Looks like rent?", answers = listOf("Rent", "Staff", "Family", "Shop"), label = { it },
                suggested = "Rent", onAnswer = {}, onSkip = {},
                leading = { LumenTile(monogram = "AM") },
                answerNote = { if (it == "Family") "Family: not counted as spending" else null },
            )

            Text("Change, sparkline and breakdown", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                LumenChange(LumenChangeDirection.Up, "7.4%", suffix = "in 6 months")
                LumenChange(LumenChangeDirection.Down, "₹4/kg")
            }
            LumenSparkline(listOf(27f, 27f, 28f, 28f, 29f, 29f), showDots = true, description = "Price rose from 27 to 29")
            LumenBarRow("Groceries", "+3.1%", 0.62f, tone = LumenTone.Olive)
            LumenBarRow("Rides", "+2.4%", 0.48f, tone = LumenTone.Sky)

            Text("Gain and loss (the user's own value)", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                LumenChange(LumenChangeDirection.Up, "₹248.00", meaning = LumenChangeMeaning.GainLoss)
                LumenChange(LumenChangeDirection.Down, "1.31%", meaning = LumenChangeMeaning.GainLoss)
            }
            Text("Status chips", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LumenStatusChip("5 OK", LumenStatusLevel.Ok)
                LumenStatusChip("Check", LumenStatusLevel.Check)
                LumenStatusChip("Action", LumenStatusLevel.Action)
                LumenStatusChip("Offline", LumenStatusLevel.Neutral)
            }

            Text("Status", style = MaterialTheme.typography.titleMedium)
            LumenStatusLine("Synced 2:32 PM")
            LumenStatusLine("Last synced yesterday, 9:10 PM", stale = true)
            LumenErrorBanner(true, "Mail stopped at 40 of 215", "Retry", {})

            Text("Skeleton", style = MaterialTheme.typography.titleMedium)
            LumenListGroup { LumenSkeletonRow(); LumenRowDivider(); LumenSkeletonRow() }
            Spacer(Modifier.height(80.dp))
        }
    }

    if (sheet) LumenBottomSheet(onDismiss = { sheet = false }, title = "Green Leaf Market") {
        LumenAmount(12000, style = LumenTheme.numeric.hero)
        Spacer(Modifier.height(8.dp))
        Text("20 Dec, 4:55 PM · from email", color = LumenTheme.colors.inkMuted)
        Spacer(Modifier.height(24.dp))
        LumenButton("Label it", { sheet = false }, Modifier.fillMaxWidth(), style = LumenButtonStyle.Tonal)
    }
    if (confirm) LumenConfirmDialog("Delete 3 items?", "This can't be undone.", "Delete", { confirm = false }, { confirm = false }, destructive = true)
}

/* ───────────────────────── List demo: every motion pattern in one screen ───────────────────────── */

private data class Entry(val id: Int, val day: String, val time: String, val name: String, val paise: Long,
                         val icon: androidx.compose.ui.graphics.vector.ImageVector, val kind: AmountKind = AmountKind.Debit, val isNew: Boolean = false)

private val months = listOf("October 2026", "November 2026", "December 2026")

@Composable
private fun ListDemoScreen() {
    val entries = remember {
        mutableStateListOf(
            Entry(1, "Tue, 22 Dec", "5:05 PM", "Maple Residency", 38400, Icons.Rounded.Home),
            Entry(2, "Tue, 22 Dec", "7:13 AM", "City Cab", 32700, Icons.Rounded.LocalTaxi),
            Entry(3, "Mon, 21 Dec", "4:56 PM", "Metro Rides", 42100, Icons.Rounded.LocalTaxi),
            Entry(4, "Mon, 21 Dec", "7:04 AM", "Refund · Pantry Box", 116200, Icons.Rounded.Restaurant, AmountKind.Reversed),
            Entry(5, "Sun, 20 Dec", "4:55 PM", "Green Leaf Market", 12000, Icons.Rounded.ShoppingBasket),
            Entry(6, "Sun, 20 Dec", "7:44 AM", "Corner Kitchen", 75600, Icons.Rounded.Restaurant),
            Entry(7, "Sat, 19 Dec", "2:19 PM", "Sunrise Mart", 46700, Icons.Rounded.ShoppingBasket),
            Entry(8, "Sat, 19 Dec", "10:03 AM", "Salary credit", 25000000, Icons.Rounded.Home, AmountKind.Credit),
        )
    }
    var month by remember { mutableIntStateOf(2) }
    var forward by remember { mutableStateOf(true) }
    var refreshing by remember { mutableStateOf(false) }
    var lifted by remember { mutableStateOf<Int?>(null) }
    var pendingDelete by remember { mutableStateOf<Entry?>(null) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val fabExpanded by remember { derivedStateOf { listState.firstVisibleItemIndex == 0 } }
    val sb = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val total = entries.filter { it.kind == AmountKind.Debit }.sumOf { it.paise } + if (month == 2) 7_000_000L else month * 1_234_500L

    fun go(delta: Int) { forward = delta > 0; month = (month + delta).coerceIn(0, months.lastIndex) }

    Scaffold(
        Modifier.nestedScroll(sb.nestedScrollConnection),
        topBar = {
            LumenCollapsingHeader(
                title = "Ledger", label = "Spent this month", scrollBehavior = sb,
                supporting = "₹8,200 more than by this day last month",
                value = { LumenRollingAmount(total) },
                collapsedValue = { Text(Inr.format(total), style = LumenTheme.numeric.row) },
                actions = { IconButton({}) { Icon(Icons.Rounded.Search, "Search") } },
                header = {
                    Row(
                        Modifier.lumenSwipeBetween(canGoNext = month < months.lastIndex, canGoPrevious = month > 0,
                            onNext = { go(1) }, onPrevious = { go(-1) }),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton({ go(-1) }, enabled = month > 0) { Icon(Icons.Rounded.ChevronLeft, "Previous month") }
                        LumenSharedAxisX(months[month], forward, Modifier.weight(1f)) { m ->
                            Text(m, style = MaterialTheme.typography.titleMedium)
                        }
                        IconButton({ go(1) }, enabled = month < months.lastIndex) { Icon(Icons.Rounded.ChevronRight, "Next month") }
                    }
                },
            )
        },
        floatingActionButton = { LumenExtendedFab("Add expense", Icons.Rounded.Add, {}, fabExpanded) },
        snackbarHost = { LumenSnackbarHost(snackbar) },
    ) { pad ->
        pendingDelete?.let { d ->
            LumenConfirmDialog("Delete this entry?", "It's removed permanently. Hide it instead if you might need it.", "Delete",
                onConfirm = { entries.remove(d); pendingDelete = null }, onDismiss = { pendingDelete = null }, destructive = true)
        }
        LumenPullToRefresh(refreshing, onRefresh = {
            scope.launch {
                refreshing = true; delay(1200)
                entries.add(0, Entry(100 + entries.size, "Tue, 22 Dec", "6:30 PM", "Morning Cafe", 15500, Icons.Rounded.Restaurant, isNew = true))
                refreshing = false
            }
        }, Modifier.padding(pad)) {
            LumenMaxWidth {
                LazyColumn(state = listState, contentPadding = PaddingValues(bottom = LumenSpace.fabClearance)) {
                    item { LumenStatusLine("Synced 2:32 PM", Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) }
                    entries.groupBy { it.day }.forEach { (day, rows) ->
                        stickyHeader(key = day) {
                            LumenSectionHeader(day, trailing = Inr.format(rows.filter { it.kind == AmountKind.Debit }.sumOf { it.paise }))
                        }
                        items(rows, key = { it.id }) { e ->
                            val index = entries.indexOf(e)
                            Box(Modifier.animateItem().lumenEnter(index).padding(vertical = 3.dp)) {
                                LumenListGroup {
                                    Box(Modifier.lumenNewHighlight(e.isNew, LumenTheme.colors.successSoft)) {
                                        LumenListRow(
                                            headline = e.name,
                                            supporting = e.time,
                                            leading = { LumenTile(tone = toneFor(e.icon), icon = e.icon) },
                                            trailing = { LumenAmount(e.paise, kind = e.kind) },
                                            onClick = {},
                                            onLongClick = { lifted = e.id },
                                            lifted = lifted == e.id,
                                            startAction = LumenSwipeAction("Label", Icons.AutoMirrored.Rounded.Label) {},
                                            // Reversible action on the easy gesture; permanent delete lives in the menu behind a confirm.
                                            endAction = LumenSwipeAction("Hide", Icons.Rounded.VisibilityOff) {
                                                val at = entries.indexOf(e)
                                                entries.remove(e)
                                                scope.launch { if (snackbar.showUndo("Hidden from this list")) entries.add(at.coerceAtMost(entries.size), e) }
                                            },
                                        )
                                    }
                                    LumenMenu(lifted == e.id, { lifted = null }, listOf(
                                        LumenMenuItem("Label") {}, LumenMenuItem("Mark as duplicate") {},
                                        LumenMenuItem("Delete…", Icons.Rounded.Delete, destructive = true, dividerBefore = true) { pendingDelete = e },
                                    ))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun toneFor(icon: androidx.compose.ui.graphics.vector.ImageVector): LumenTone = when (icon) {
    Icons.Rounded.Restaurant -> LumenTone.Plum
    Icons.Rounded.LocalTaxi -> LumenTone.Sky
    Icons.Rounded.ShoppingBasket -> LumenTone.Olive
    else -> LumenTone.Neutral
}

/* ───────────────────────── Empty and loading ───────────────────────── */

@Composable
private fun EmptyScreen() {
    var loading by remember { mutableStateOf(true) }
    androidx.compose.runtime.LaunchedEffect(Unit) { delay(1800); loading = false }
    Scaffold(topBar = { LumenTopBar("Empty") }) { pad ->
        Box(Modifier.padding(pad).fillMaxSize()) {
            AnimatedVisibility(loading) { LumenSkeletonList() }
            AnimatedVisibility(!loading) {
                LumenEmptyState(
                    title = "Nothing here yet",
                    message = "Items you add show up here, newest first.",
                    action = { LumenButton("Add the first one", {}, style = LumenButtonStyle.Tonal, icon = Icons.Rounded.Add) },
                )
            }
        }
    }
}

