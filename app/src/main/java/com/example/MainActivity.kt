package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.GlobalSearchDialog
import com.example.ui.components.OnlineStatusBadge
import com.example.ui.components.PulseLogoBadge
import com.example.ui.screens.CollaborateScreen
import com.example.ui.screens.CritiqueScreen
import com.example.ui.screens.DiagramsScreen
import com.example.ui.screens.OverviewScreen
import com.example.ui.screens.PaperScreen
import com.example.ui.screens.SimulatorScreen
import com.example.ui.theme.ProjectResQTheme
import com.example.ui.theme.ResQTheme
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.ResQViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: ResQViewModel = viewModel()
            val darkOverride by vm.darkModeOverride.collectAsStateWithLifecycle()
            val isDark = darkOverride ?: isSystemInDarkTheme()

            ProjectResQTheme(darkTheme = isDark) {
                ResQAppShell(viewModel = vm, isDark = isDark)
            }
        }
    }
}

@Composable
private fun ResQAppShell(
    viewModel: ResQViewModel,
    isDark: Boolean
) {
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val fontScale by viewModel.paperFontScale.collectAsStateWithLifecycle()
    val bookmarkedIds by viewModel.bookmarkedSectionIds.collectAsStateWithLifecycle()
    val pendingSectionId by viewModel.pendingPaperSectionId.collectAsStateWithLifecycle()
    val simState by viewModel.simState.collectAsStateWithLifecycle()
    val critiqueNotes by viewModel.critiqueNotes.collectAsStateWithLifecycle()
    val contactRequests by viewModel.contactRequests.collectAsStateWithLifecycle()
    val searchVisible by viewModel.searchVisible.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    val searchHits = remember(searchQuery, searchVisible, critiqueNotes.size) {
        if (searchVisible) viewModel.computeSearchHits(searchQuery) else emptyList()
    }

    // Back from secondary tab returns to Overview
    BackHandler(enabled = activeTab != AppTab.OVERVIEW && !searchVisible) {
        viewModel.selectTab(AppTab.OVERVIEW)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ResQTheme.colors.canvas)
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown &&
                    event.key == Key.K &&
                    (event.isCtrlPressed || event.isMetaPressed)
                ) {
                    viewModel.openSearch()
                    true
                } else {
                    false
                }
            }
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 680.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = ResQTheme.colors.canvas,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    ResQTopBar(
                        isOnline = isOnline,
                        isDark = isDark,
                        onOpenSearch = { viewModel.openSearch() },
                        onToggleDarkMode = { viewModel.toggleDarkMode(isDark) }
                    )
                },
                bottomBar = {
                    if (!useRail) {
                        ResQBottomBar(
                            activeTab = activeTab,
                            onSelectTab = { viewModel.selectTab(it) }
                        )
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        ResQNavigationRail(
                            activeTab = activeTab,
                            onSelectTab = { viewModel.selectTab(it) }
                        )
                        VerticalDivider(color = ResQTheme.colors.hairline)
                    }

                    AnimatedContent(
                        targetState = activeTab,
                        label = "active_screen",
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) { tab ->
                        when (tab) {
                            AppTab.OVERVIEW -> OverviewScreen(
                                onOpenPaper = { viewModel.selectTab(AppTab.PAPER) },
                                onOpenSimulator = {
                                    viewModel.setSimSubTab(0)
                                    viewModel.selectTab(AppTab.SIMULATOR)
                                },
                                onOpenAnalytics = {
                                    viewModel.setSimSubTab(1)
                                    viewModel.selectTab(AppTab.SIMULATOR)
                                }
                            )
                            AppTab.PAPER -> PaperScreen(
                                fontScale = fontScale,
                                bookmarkedIds = bookmarkedIds,
                                pendingSectionId = pendingSectionId,
                                onConsumePendingSection = { viewModel.consumePendingPaperSection() },
                                onAdjustFontScale = { viewModel.adjustPaperFontScale(it) },
                                onToggleBookmark = { viewModel.toggleBookmark(it) }
                            )
                            AppTab.SIMULATOR -> SimulatorScreen(
                                state = simState,
                                onSelectSubTab = { viewModel.setSimSubTab(it) },
                                onSelectScenario = { viewModel.setSimScenario(it) },
                                onSelectStageManual = { viewModel.selectPipelineStageManual(it) },
                                onCancelOverride = { viewModel.cancelOverride() },
                                onReset = { viewModel.resetSimulator() },
                                onToggleBeep = { viewModel.toggleBeep() },
                                onToggleStreamRunning = { viewModel.toggleStreamRunning() },
                                onClearLog = { viewModel.clearEventLog() },
                                onExportLogJson = { viewModel.buildEventLogJson() },
                                onExportStreamCsv = { viewModel.buildAnalyticsStreamCsv() },
                                onExportStreamJson = { viewModel.buildAnalyticsStreamJson() }
                            )
                            AppTab.DIAGRAMS -> DiagramsScreen()
                            AppTab.CRITIQUE -> CritiqueScreen(
                                notes = critiqueNotes,
                                onAddNote = { qId, tag, text, author ->
                                    viewModel.addCritiqueNote(qId, tag, text, author)
                                },
                                onSetReviewed = { id, reviewed ->
                                    viewModel.setCritiqueNoteReviewed(id, reviewed)
                                },
                                onDeleteNote = { viewModel.deleteCritiqueNote(it) }
                            )
                            AppTab.COLLABORATE -> CollaborateScreen(
                                requests = contactRequests,
                                onSubmitRequest = { n, e, a, i, m ->
                                    viewModel.addContactRequest(n, e, a, i, m)
                                },
                                onDeleteRequest = { viewModel.deleteContactRequest(it) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (searchVisible) {
        GlobalSearchDialog(
            query = searchQuery,
            hits = searchHits,
            onQueryChange = { viewModel.updateSearchQuery(it) },
            onSelectHit = { hit ->
                viewModel.closeSearch()
                if (hit.id == "sim_analytics") {
                    viewModel.setSimSubTab(1)
                    viewModel.selectTab(AppTab.SIMULATOR)
                } else if (hit.targetSectionId != null) {
                    viewModel.navigateToPaperSection(hit.targetSectionId)
                } else {
                    viewModel.selectTab(hit.tab)
                }
            },
            onDismiss = { viewModel.closeSearch() }
        )
    }
}

@Composable
private fun ResQTopBar(
    isOnline: Boolean,
    isDark: Boolean,
    onOpenSearch: () -> Unit,
    onToggleDarkMode: () -> Unit
) {
    Surface(
        color = ResQTheme.colors.card,
        tonalElevation = 1.dp,
        border = BorderStroke(0.5.dp, ResQTheme.colors.hairline)
    ) {
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    PulseLogoBadge(size = 34.dp)
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = ResQTheme.colors.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(R.string.brand_product),
                            style = MaterialTheme.typography.labelSmall,
                            color = ResQTheme.colors.teal,
                            maxLines = 1
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    OnlineStatusBadge(isOnline = isOnline)
                    Spacer(modifier = Modifier.width(2.dp))
                    IconButton(
                        onClick = onOpenSearch,
                        modifier = Modifier.testTag("topbar_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = stringResource(R.string.action_search),
                            tint = ResQTheme.colors.ink
                        )
                    }
                    IconButton(
                        onClick = onToggleDarkMode,
                        modifier = Modifier.testTag("topbar_theme_toggle")
                    ) {
                        Icon(
                            imageVector = if (isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                            contentDescription = stringResource(R.string.action_toggle_theme),
                            tint = ResQTheme.colors.ink
                        )
                    }
                }
            }
            HorizontalDivider(color = ResQTheme.colors.hairline)
        }
    }
}

@Composable
private fun ResQBottomBar(
    activeTab: AppTab,
    onSelectTab: (AppTab) -> Unit
) {
    Surface(
        color = ResQTheme.colors.card,
        tonalElevation = 2.dp
    ) {
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
            HorizontalDivider(color = ResQTheme.colors.hairline)
            NavigationBar(
                containerColor = ResQTheme.colors.card,
                tonalElevation = 0.dp,
                windowInsets = WindowInsets(0, 0, 0, 0)
            ) {
                AppTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { onSelectTab(tab) },
                        icon = {
                            Icon(
                                imageVector = tabIcon(tab, selected),
                                contentDescription = tab.label,
                                modifier = Modifier.size(21.dp)
                            )
                        },
                        label = {
                            Text(
                                text = tab.shortLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Clip
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ResQTheme.colors.navy,
                            selectedTextColor = ResQTheme.colors.navy,
                            indicatorColor = ResQTheme.colors.navyTint,
                            unselectedIconColor = ResQTheme.colors.inkMuted,
                            unselectedTextColor = ResQTheme.colors.inkMuted
                        ),
                        modifier = Modifier.testTag("nav_tab_${tab.route}")
                    )
                }
            }
        }
    }
}

@Composable
private fun ResQNavigationRail(
    activeTab: AppTab,
    onSelectTab: (AppTab) -> Unit
) {
    NavigationRail(
        containerColor = ResQTheme.colors.card,
        windowInsets = WindowInsets(0, 0, 0, 0),
        modifier = Modifier
            .fillMaxHeight()
            .padding(top = 8.dp)
    ) {
        AppTab.entries.forEach { tab ->
            val selected = activeTab == tab
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = tabIcon(tab, selected),
                        contentDescription = tab.label
                    )
                },
                label = {
                    Text(
                        text = tab.shortLabel,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = ResQTheme.colors.navy,
                    selectedTextColor = ResQTheme.colors.navy,
                    indicatorColor = ResQTheme.colors.navyTint,
                    unselectedIconColor = ResQTheme.colors.inkMuted,
                    unselectedTextColor = ResQTheme.colors.inkMuted
                ),
                modifier = Modifier.testTag("rail_tab_${tab.route}")
            )
        }
    }
}

private fun tabIcon(tab: AppTab, selected: Boolean): ImageVector = when (tab) {
    AppTab.OVERVIEW -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
    AppTab.PAPER -> if (selected) Icons.AutoMirrored.Filled.MenuBook else Icons.AutoMirrored.Outlined.MenuBook
    AppTab.SIMULATOR -> if (selected) Icons.Filled.MonitorHeart else Icons.Outlined.MonitorHeart
    AppTab.DIAGRAMS -> if (selected) Icons.Filled.AccountTree else Icons.Outlined.AccountTree
    AppTab.CRITIQUE -> if (selected) Icons.Filled.RateReview else Icons.Outlined.RateReview
    AppTab.COLLABORATE -> if (selected) Icons.Filled.Groups else Icons.Outlined.Groups
}
