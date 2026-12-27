package com.yc.iqoolike.ui.screens

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ScrollState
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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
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
import androidx.compose.material.icons.outlined.WrapText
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yc.iqoolike.data.LogEntry
import com.yc.iqoolike.ui.components.EmptyStateView
import com.yc.iqoolike.ui.components.ScrollbarLazyColumn
import com.yc.iqoolike.ui.components.copyTextToClipboard
import com.yc.iqoolike.ui.theme.AppRadii
import com.yc.iqoolike.ui.theme.AppSpacing
import com.yc.iqoolike.ui.theme.LogTextStyle
import com.yc.iqoolike.ui.theme.TabularNumberStyle
import com.yc.iqoolike.ui.theme.semanticColors
import com.yc.iqoolike.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class LogPriority(
    val code: String,
    val rank: Int,
    val label: String
) {
    VERBOSE("V", 0, "V"),
    DEBUG("D", 1, "D"),
    INFO("I", 2, "I"),
    WARN("W", 3, "W"),
    ERROR("E", 4, "E"),
    FATAL("F", 5, "F");

    companion object {
        fun from(raw: String): LogPriority = when (raw.uppercase(Locale.ROOT)) {
            "V", "VERBOSE" -> VERBOSE
            "D", "DEBUG" -> DEBUG
            "I", "INFO" -> INFO
            "W", "WARN", "WARNING" -> WARN
            "E", "ERROR" -> ERROR
            "F", "FATAL", "A", "ASSERT" -> FATAL
            else -> INFO
        }
    }
}

private fun formatLogcatTimeLine(entry: LogEntry, timeStr: String): String {
    val priority = LogPriority.from(entry.level)
    return "$timeStr ${priority.code}/${entry.tag}: ${entry.message}"
}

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
    softWrap: Boolean,
    onSoftWrapChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val logs by viewModel.logs.collectAsState()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val semantic = MaterialTheme.semanticColors
    val horizontalScrollState = rememberScrollState()

    val minPriority = remember(selectedLevel) { LogPriority.from(selectedLevel) }
    val timeFormat = remember { SimpleDateFormat("MM-dd HH:mm:ss.SSS", Locale.getDefault()) }

    val filteredLogs = remember(logs, minPriority, searchQuery) {
        logs.filter { entry ->
            val matchPriority = LogPriority.from(entry.level).rank >= minPriority.rank
            val matchQuery = searchQuery.isBlank() ||
                entry.message.contains(searchQuery, ignoreCase = true) ||
                entry.tag.contains(searchQuery, ignoreCase = true)
            matchPriority && matchQuery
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
                        text = "Logcat",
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
                    onClick = { onSoftWrapChange(!softWrap) },
                    modifier = Modifier.size(AppSpacing.MinTouchTarget)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WrapText,
                        contentDescription = if (softWrap) "切换为不换行横滑" else "切换为自动换行",
                        tint = if (softWrap) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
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
                        filteredLogs.forEach { entry ->
                            sb.appendLine(formatLogcatTimeLine(entry, timeFormat.format(Date(entry.timestamp))))
                        }
                        copyTextToClipboard(
                            context = context,
                            label = "Logcat",
                            text = sb.toString().trimEnd('\n'),
                            toastMessage = "已复制 ${filteredLogs.size} 行日志"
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

        // 搜索与标准 Logcat 最低优先级筛选栏（V/D/I/W/E/F）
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
                        text = "筛选 tag 或日志内容",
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
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LogPriority.entries.forEach { priority ->
                    val labelText = when (priority) {
                        LogPriority.VERBOSE -> "V 全部"
                        LogPriority.FATAL -> "F"
                        else -> "${priority.label}+"
                    }
                    FilterChip(
                        selected = minPriority == priority,
                        onClick = { onLevelChange(priority.code) },
                        label = {
                            Text(
                                text = labelText,
                                style = MaterialTheme.typography.labelMedium.merge(TabularNumberStyle)
                            )
                        },
                        shape = RoundedCornerShape(AppRadii.Control),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        HorizontalDivider(thickness = 0.5.dp, color = semantic.hairline)

        // 连续 Android Logcat (-v time) 等宽文本流，无卡片与条目分割线
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceContainerLowest)
        ) {
            when {
                logs.isEmpty() -> {
                    EmptyStateView(
                        icon = Icons.Outlined.Terminal,
                        title = "暂无日志输出",
                        description = "宿主启动或触发操作后，日志将以标准 Logcat 格式连续输出在此处。"
                    )
                }
                filteredLogs.isEmpty() -> {
                    EmptyStateView(
                        icon = Icons.Outlined.SearchOff,
                        title = "没有匹配的日志",
                        description = "当前级别为 ${if (minPriority == LogPriority.FATAL) "F" else "${minPriority.code}+"}，请降低级别或修改关键词。",
                        actionLabel = "重置筛选",
                        onAction = {
                            onLevelChange(LogPriority.VERBOSE.code)
                            onSearchQueryChange("")
                        }
                    )
                }
                else -> {
                    ScrollbarLazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 6.dp)
                    ) {
                        items(filteredLogs, key = { it.id }) { logEntry ->
                            val timeStr = timeFormat.format(Date(logEntry.timestamp))
                            LogcatLine(
                                log = logEntry,
                                timeStr = timeStr,
                                softWrap = softWrap,
                                horizontalScrollState = horizontalScrollState,
                                onCopy = {
                                    copyTextToClipboard(
                                        context = context,
                                        label = "日志行",
                                        text = formatLogcatTimeLine(logEntry, timeStr),
                                        toastMessage = "已复制该行 Logcat"
                                    )
                                }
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
private fun LogcatLine(
    log: LogEntry,
    timeStr: String,
    softWrap: Boolean,
    horizontalScrollState: ScrollState,
    onCopy: () -> Unit
) {
    val semantic = MaterialTheme.semanticColors
    val priority = LogPriority.from(log.level)

    val (priorityColor, rowBg) = when (priority) {
        LogPriority.VERBOSE -> MaterialTheme.colorScheme.onSurfaceVariant to MaterialTheme.colorScheme.surfaceContainerLowest
        LogPriority.DEBUG -> semantic.debug to MaterialTheme.colorScheme.surfaceContainerLowest
        LogPriority.INFO -> semantic.success to MaterialTheme.colorScheme.surfaceContainerLowest
        LogPriority.WARN -> semantic.warning to MaterialTheme.colorScheme.surfaceContainerLowest
        LogPriority.ERROR -> semantic.error to semantic.errorContainer.copy(alpha = 0.22f)
        LogPriority.FATAL -> semantic.error to semantic.errorContainer.copy(alpha = 0.36f)
    }

    val messageColor = when (priority) {
        LogPriority.VERBOSE -> MaterialTheme.colorScheme.onSurfaceVariant
        LogPriority.ERROR, LogPriority.FATAL -> semantic.error
        LogPriority.WARN -> semantic.warning
        else -> MaterialTheme.colorScheme.onSurface
    }

    val timeColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)

    val lineText = remember(log.id, timeStr, priority, log.tag, log.message, priorityColor, messageColor, timeColor) {
        buildAnnotatedString {
            withStyle(SpanStyle(color = timeColor)) {
                append(timeStr)
                append(' ')
            }
            withStyle(SpanStyle(color = priorityColor, fontWeight = FontWeight.Medium)) {
                append(priority.code)
                append('/')
                append(log.tag)
                append(": ")
            }
            withStyle(SpanStyle(color = messageColor)) {
                append(log.message)
            }
        }
    }

    val scrollModifier = if (softWrap) {
        Modifier
    } else {
        Modifier.horizontalScroll(horizontalScrollState)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(rowBg)
            .clickable(onClick = onCopy)
    ) {
        SelectionContainer {
            Text(
                text = lineText,
                style = LogTextStyle.copy(
                    fontSize = 11.sp,
                    lineHeight = 15.5.sp
                ).merge(TabularNumberStyle),
                softWrap = softWrap,
                modifier = scrollModifier
                    .padding(horizontal = 10.dp, vertical = 1.5.dp)
            )
        }
    }
}
