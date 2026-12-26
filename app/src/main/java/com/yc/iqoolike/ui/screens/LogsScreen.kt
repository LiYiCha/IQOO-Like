package com.yc.iqoolike.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.outlined.VerticalAlignBottom
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yc.iqoolike.data.LogEntry
import com.yc.iqoolike.ui.components.EmptyStateView
import com.yc.iqoolike.ui.components.ScrollbarLazyColumn
import com.yc.iqoolike.ui.components.copyTextToClipboard
import com.yc.iqoolike.ui.theme.AppRadii
import com.yc.iqoolike.ui.theme.AppSpacing
import com.yc.iqoolike.ui.theme.LogTextStyle
import com.yc.iqoolike.ui.theme.MonospaceFont
import com.yc.iqoolike.ui.theme.TabularNumberStyle
import com.yc.iqoolike.ui.theme.semanticColors
import com.yc.iqoolike.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogsScreen(
    viewModel: MainViewModel,
    listState: LazyListState,
    selectedLevel: String,
    onLevelChange: (String) -> Unit,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    autoScroll: Boolean,
    onAutoScrollChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val logs by viewModel.logs.collectAsState()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val semantic = MaterialTheme.semanticColors

    val filteredLogs = remember(logs, selectedLevel, searchQuery) {
        logs.filter { entry ->
            val matchLevel = selectedLevel == "ALL" || entry.level.equals(selectedLevel, ignoreCase = true)
            val matchQuery = searchQuery.isBlank() ||
                entry.message.contains(searchQuery, ignoreCase = true) ||
                entry.tag.contains(searchQuery, ignoreCase = true)
            matchLevel && matchQuery
        }
    }

    val isAtBottom by remember(listState, filteredLogs.size) {
        derivedStateOf {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            filteredLogs.isEmpty() || lastVisible >= filteredLogs.size - 2
        }
    }

    LaunchedEffect(filteredLogs.size, autoScroll) {
        if (autoScroll && filteredLogs.isNotEmpty()) {
            listState.scrollToItem(filteredLogs.size - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .imePadding()
    ) {
        TopAppBar(
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "运行日志",
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1
                    )
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Text(
                            text = "${filteredLogs.size}",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelMedium.merge(TabularNumberStyle),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            actions = {
                IconButton(
                    onClick = { onAutoScrollChange(!autoScroll) },
                    modifier = Modifier.size(AppSpacing.MinTouchTarget)
                ) {
                    Icon(
                        imageVector = if (autoScroll) Icons.Outlined.VerticalAlignBottom else Icons.Outlined.Pause,
                        contentDescription = if (autoScroll) "自动滚动开" else "自动滚动暂停",
                        tint = if (autoScroll) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
                IconButton(
                    enabled = filteredLogs.isNotEmpty(),
                    onClick = {
                        val sb = StringBuilder()
                        val fullFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.getDefault())
                        filteredLogs.forEach {
                            sb.append("[${fullFormat.format(Date(it.timestamp))}] [${it.level}] [${it.tag}]: ${it.message}\n")
                        }
                        copyTextToClipboard(
                            context = context,
                            label = "日志",
                            text = sb.toString(),
                            toastMessage = "已复制 ${filteredLogs.size} 条日志"
                        )
                    },
                    modifier = Modifier.size(AppSpacing.MinTouchTarget)
                ) {
                    Icon(Icons.Outlined.ContentCopy, contentDescription = "复制全部日志")
                }
                IconButton(
                    enabled = logs.isNotEmpty(),
                    onClick = { viewModel.clearLogs() },
                    modifier = Modifier.size(AppSpacing.MinTouchTarget)
                ) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "清空日志")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
        )

        // 无外框搜索与级别筛选栏
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.ScreenHorizontal, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        text = "搜索标签或日志内容",
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp)
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchQueryChange("") },
                            modifier = Modifier.size(AppSpacing.MinTouchTarget)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "清除搜索",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium,
                shape = RoundedCornerShape(AppRadii.Control),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = semantic.hairline
                )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "ALL" to "全部",
                    "INFO" to "信息",
                    "WARN" to "警告",
                    "ERROR" to "错误",
                    "DEBUG" to "调试"
                ).forEach { (key, label) ->
                    FilterChip(
                        selected = selectedLevel == key,
                        onClick = { onLevelChange(key) },
                        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                        shape = RoundedCornerShape(AppRadii.Control),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        HorizontalDivider(thickness = 0.5.dp, color = semantic.hairline)

        // 扁平控制台日志流
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
        ) {
            when {
                logs.isEmpty() -> {
                    EmptyStateView(
                        icon = Icons.Outlined.Terminal,
                        title = "暂无调试日志",
                        description = "宿主启动或触发拉取后，相关运行日志会实时汇聚到这里。"
                    )
                }
                filteredLogs.isEmpty() -> {
                    EmptyStateView(
                        icon = Icons.Outlined.SearchOff,
                        title = "没有匹配的日志",
                        description = "请调整搜索关键词或日志级别筛选。",
                        actionLabel = "重置筛选",
                        onAction = {
                            onLevelChange("ALL")
                            onSearchQueryChange("")
                        }
                    )
                }
                else -> {
                    val timeFormat = remember { SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault()) }

                    ScrollbarLazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 20.dp)
                    ) {
                        items(filteredLogs, key = { it.id }) { logEntry ->
                            ConsoleLogRow(
                                log = logEntry,
                                timeStr = timeFormat.format(Date(logEntry.timestamp)),
                                onCopy = {
                                    copyTextToClipboard(
                                        context = context,
                                        label = "单条日志",
                                        text = "[${logEntry.level}] [${logEntry.tag}] ${logEntry.message}"
                                    )
                                }
                            )
                            HorizontalDivider(
                                thickness = 0.5.dp,
                                color = semantic.hairline
                            )
                        }
                    }

                    // 外层有 ColumnScope，需显式调用顶层 AnimatedVisibility 避免接收器歧义
                    androidx.compose.animation.AnimatedVisibility(
                        visible = !isAtBottom,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 24.dp, bottom = 16.dp)
                    ) {
                        SmallFloatingActionButton(
                            onClick = {
                                coroutineScope.launch {
                                    listState.animateScrollToItem((filteredLogs.size - 1).coerceAtLeast(0))
                                }
                            },
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            shape = CircleShape
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.KeyboardArrowDown,
                                contentDescription = "跳转到底部"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConsoleLogRow(
    log: LogEntry,
    timeStr: String,
    onCopy: () -> Unit
) {
    val semantic = MaterialTheme.semanticColors
    val upperLevel = log.level.uppercase(Locale.ROOT)
    val (levelColor, levelBg) = when (upperLevel) {
        "ERROR" -> semantic.error to semantic.errorContainer
        "WARN" -> semantic.warning to semantic.warningContainer
        "DEBUG" -> semantic.debug to semantic.debugContainer
        else -> semantic.success to semantic.successContainer
    }
    val rowBg = if (upperLevel == "ERROR") {
        semantic.errorContainer.copy(alpha = 0.35f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(rowBg)
            .clickable(onClick = onCopy)
            .padding(horizontal = AppSpacing.ScreenHorizontal, vertical = 9.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(AppRadii.Badge),
                color = levelBg
            ) {
                Text(
                    text = upperLevel,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp
                    ),
                    color = levelColor
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = log.tag,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = timeStr,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = MonospaceFont,
                    fontSize = 10.5.sp
                ).merge(TabularNumberStyle),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = log.message,
            style = LogTextStyle,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
