package com.yc.iqoolike.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.yc.iqoolike.ui.components.AppMotion
import com.yc.iqoolike.ui.components.rememberReducedMotion
import com.yc.iqoolike.ui.theme.semanticColors
import com.yc.iqoolike.ui.viewmodel.MainViewModel

enum class NavigationTab(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    FETCH("获取", Icons.Filled.Download, Icons.Outlined.Download),
    HISTORY("历史", Icons.Filled.History, Icons.Outlined.History),
    LOGS("日志", Icons.Filled.Terminal, Icons.Outlined.Terminal),
    SETTINGS("设置", Icons.Filled.Settings, Icons.Outlined.Settings)
}

@Composable
fun MainScreen(viewModel: MainViewModel) {
    var currentTab by rememberSaveable { mutableStateOf(NavigationTab.FETCH) }
    val reducedMotion = rememberReducedMotion()
    val snackbarHostState = remember { SnackbarHostState() }

    // Hoist scroll & filter states so tab switching never resets position or filters
    val fetchScrollState = rememberScrollState()
    val historyListState = rememberLazyListState()
    val logsListState = rememberLazyListState()
    val settingsScrollState = rememberScrollState()

    var historyFilter by rememberSaveable { mutableStateOf("ALL") }
    var logsSelectedLevel by rememberSaveable { mutableStateOf("V") }
    var logsSearchQuery by rememberSaveable { mutableStateOf("") }
    var logsAutoScroll by rememberSaveable { mutableStateOf(true) }
    var logsSoftWrap by rememberSaveable { mutableStateOf(true) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            Column {
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = MaterialTheme.semanticColors.hairline
                )
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    tonalElevation = 0.dp
                ) {
                    NavigationTab.entries.forEach { tab ->
                        val selected = currentTab == tab
                        NavigationBarItem(
                            selected = selected,
                            onClick = { currentTab = tab },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.title
                                )
                            },
                            label = {
                                Text(
                                    text = tab.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()),
            color = MaterialTheme.colorScheme.surface
        ) {
            AnimatedContent(
                targetState = currentTab,
                transitionSpec = { AppMotion.tabTransition(reducedMotion) },
                label = "tabContent"
            ) { tab ->
                when (tab) {
                    NavigationTab.FETCH -> TokenFetchScreen(
                        viewModel = viewModel,
                        scrollState = fetchScrollState,
                        snackbarHostState = snackbarHostState
                    )
                    NavigationTab.HISTORY -> HistoryScreen(
                        viewModel = viewModel,
                        listState = historyListState,
                        selectedFilter = historyFilter,
                        onFilterChange = { historyFilter = it },
                        snackbarHostState = snackbarHostState
                    )
                    NavigationTab.LOGS -> LogsScreen(
                        viewModel = viewModel,
                        listState = logsListState,
                        selectedLevel = logsSelectedLevel,
                        onLevelChange = { logsSelectedLevel = it },
                        searchQuery = logsSearchQuery,
                        onSearchQueryChange = { logsSearchQuery = it },
                        autoScroll = logsAutoScroll,
                        onAutoScrollChange = { logsAutoScroll = it },
                        softWrap = logsSoftWrap,
                        onSoftWrapChange = { logsSoftWrap = it }
                    )
                    NavigationTab.SETTINGS -> SettingsScreen(
                        viewModel = viewModel,
                        scrollState = settingsScrollState
                    )
                }
            }
        }
    }
}
