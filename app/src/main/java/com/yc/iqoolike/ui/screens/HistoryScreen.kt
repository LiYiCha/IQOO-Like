package com.yc.iqoolike.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FilterAltOff
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yc.iqoolike.data.TokenModel
import com.yc.iqoolike.ui.components.EmptyStateView
import com.yc.iqoolike.ui.components.GroupedSurface
import com.yc.iqoolike.ui.components.KeyValueRow
import com.yc.iqoolike.ui.components.MonospaceFieldRow
import com.yc.iqoolike.ui.components.ScrollbarLazyColumn
import com.yc.iqoolike.ui.components.StatusDotPill
import com.yc.iqoolike.ui.components.StatusTone
import com.yc.iqoolike.ui.components.copyTextToClipboard
import com.yc.iqoolike.ui.theme.AppRadii
import com.yc.iqoolike.ui.theme.AppSpacing
import com.yc.iqoolike.ui.theme.CodeTextStyle
import com.yc.iqoolike.ui.theme.TabularNumberStyle
import com.yc.iqoolike.ui.theme.semanticColors
import com.yc.iqoolike.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    viewModel: MainViewModel,
    listState: LazyListState,
    selectedFilter: String,
    onFilterChange: (String) -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val historyList by viewModel.historyList.collectAsState()
    val semantic = MaterialTheme.semanticColors

    var showClearConfirm by remember { mutableStateOf(false) }
    var selectedItemForDetail by remember { mutableStateOf<TokenModel?>(null) }
    var pendingDeleteItem by remember { mutableStateOf<TokenModel?>(null) }

    // 切换页面或销毁时提交尚未撤销的删除并关闭失效的 Snackbar
    DisposableEffect(Unit) {
        onDispose {
            pendingDeleteItem?.let {
                snackbarHostState.currentSnackbarData?.dismiss()
                viewModel.removeHistoryItem(it)
                pendingDeleteItem = null
            }
        }
    }

    val visibleBaseList = remember(historyList, pendingDeleteItem) {
        val pendingId = pendingDeleteItem?.id
        if (pendingId == null) historyList else historyList.filterNot { it.id == pendingId }
    }

    val counts = remember(visibleBaseList) {
        val valid = visibleBaseList.count { !it.isExpired && !it.isExpiringSoon }
        val soon = visibleBaseList.count { it.isExpiringSoon }
        val expired = visibleBaseList.count { it.isExpired }
        Triple(valid, soon, expired)
    }

    val filteredList = remember(visibleBaseList, selectedFilter) {
        when (selectedFilter) {
            "VALID" -> visibleBaseList.filter { !it.isExpired && !it.isExpiringSoon }
            "SOON" -> visibleBaseList.filter { it.isExpiringSoon }
            "EXPIRED" -> visibleBaseList.filter { it.isExpired }
            else -> visibleBaseList
        }
    }

    fun requestDeleteWithUndo(item: TokenModel) {
        // 如果之前还有待删除项，先落盘删除
        pendingDeleteItem?.let { viewModel.removeHistoryItem(it) }
        pendingDeleteItem = item
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = "已删除 UID ${item.userId}",
                actionLabel = "撤销",
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                if (pendingDeleteItem?.id == item.id) {
                    pendingDeleteItem = null
                }
            } else {
                if (pendingDeleteItem?.id == item.id) {
                    viewModel.removeHistoryItem(item)
                    pendingDeleteItem = null
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        TopAppBar(
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "历史记录",
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1
                    )
                    if (visibleBaseList.isNotEmpty()) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Text(
                                text = "${visibleBaseList.size}",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelMedium.merge(TabularNumberStyle),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            },
            actions = {
                if (visibleBaseList.isNotEmpty()) {
                    IconButton(
                        onClick = { showClearConfirm = true },
                        modifier = Modifier.size(AppSpacing.MinTouchTarget)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "清空历史记录"
                        )
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
        )

        if (visibleBaseList.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = AppSpacing.ScreenHorizontal, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val filters = listOf(
                    "ALL" to "全部 ${visibleBaseList.size}",
                    "VALID" to "有效 ${counts.first}",
                    "SOON" to "临期 ${counts.second}",
                    "EXPIRED" to "过期 ${counts.third}"
                )
                filters.forEach { (key, label) ->
                    FilterChip(
                        selected = selectedFilter == key,
                        onClick = { onFilterChange(key) },
                        label = {
                            Text(
                                text = label,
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
            HorizontalDivider(thickness = 0.5.dp, color = semantic.hairline)
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when {
                visibleBaseList.isEmpty() -> {
                    EmptyStateView(
                        icon = Icons.Outlined.History,
                        title = "暂无历史凭证",
                        description = "每次成功获取的 Token 快照会自动归档到这里，方便回溯和复制。"
                    )
                }
                filteredList.isEmpty() -> {
                    EmptyStateView(
                        icon = Icons.Outlined.FilterAltOff,
                        title = "当前筛选下无记录",
                        description = "切换筛选条件即可查看其余历史凭证。",
                        actionLabel = "显示全部",
                        onAction = { onFilterChange("ALL") }
                    )
                }
                else -> {
                    ScrollbarLazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            horizontal = AppSpacing.ScreenHorizontal,
                            vertical = 12.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        itemsIndexed(
                            items = filteredList,
                            key = { _, item -> item.id }
                        ) { _, item ->
                            HistoryItemRow(
                                item = item,
                                onClick = { selectedItemForDetail = item },
                                onCopy = { copyTextToClipboard(context, "accessToken", item.accessToken) },
                                onDelete = { requestDeleteWithUndo(item) }
                            )
                        }
                    }
                }
            }
        }
    }

    // 清空确认弹窗（可滚动）
    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("清空历史记录") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        text = "确定删除本地保存的全部 ${visibleBaseList.size} 条历史 Token 记录吗？此操作无法撤销。",
                        style = MaterialTheme.typography.bodyMedium.merge(TabularNumberStyle)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    pendingDeleteItem = null
                    viewModel.clearHistory()
                    showClearConfirm = false
                }) {
                    Text("确定清空", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("取消")
                }
            }
        )
    }

    // 全字段可滚动详情 ModalBottomSheet
    selectedItemForDetail?.let { item ->
        TokenDetailBottomSheet(
            item = item,
            onDismiss = { selectedItemForDetail = null },
            onCopyField = { label, value -> copyTextToClipboard(context, label, value) }
        )
    }
}

@Composable
private fun HistoryItemRow(
    item: TokenModel,
    onClick: () -> Unit,
    onCopy: () -> Unit,
    onDelete: () -> Unit
) {
    val semantic = MaterialTheme.semanticColors
    val (statusText, statusColor) = when {
        item.isExpired -> "已过期" to semantic.error
        item.isExpiringSoon -> "临期 · ${item.remainingSummary}" to semantic.warning
        else -> item.remainingSummary to semantic.success
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(AppRadii.Card))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(AppRadii.Card),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(0.5.dp, semantic.hairline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 语义状态小圆点
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(statusColor)
            )
            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (item.userId > 0L) "UID ${item.userId}" else "未识别 UID",
                        style = MaterialTheme.typography.titleMedium.merge(TabularNumberStyle),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall.merge(TabularNumberStyle),
                        color = statusColor,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = item.shortTime,
                        style = MaterialTheme.typography.labelSmall.merge(TabularNumberStyle),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                Text(
                    text = item.accessToken.ifEmpty { "空凭证" },
                    style = CodeTextStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onCopy,
                enabled = item.accessToken.isNotEmpty(),
                modifier = Modifier.size(AppSpacing.MinTouchTarget)
            ) {
                Icon(
                    imageVector = Icons.Outlined.ContentCopy,
                    contentDescription = "复制 accessToken",
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(AppSpacing.MinTouchTarget)
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "删除记录",
                    modifier = Modifier.size(19.dp),
                    tint = semantic.error.copy(alpha = 0.85f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TokenDetailBottomSheet(
    item: TokenModel,
    onDismiss: () -> Unit,
    onCopyField: (String, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val semantic = MaterialTheme.semanticColors
    val (statusLabel, statusTone) = when {
        item.isExpired -> "已过期" to StatusTone.Error
        item.isExpiringSoon -> "临期 · ${item.remainingSummary}" to StatusTone.Warning
        else -> "有效 · ${item.remainingSummary}" to StatusTone.Success
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = AppRadii.Sheet, topEnd = AppRadii.Sheet)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.ScreenHorizontal),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (item.userId > 0L) "UID ${item.userId}" else "凭证详情",
                        style = MaterialTheme.typography.titleLarge.merge(TabularNumberStyle),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    StatusDotPill(label = statusLabel, tone = statusTone)
                }
                Text(
                    text = "捕获时间 ${item.formattedTime} · 来源 ${item.source}",
                    style = MaterialTheme.typography.bodySmall.merge(TabularNumberStyle),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(thickness = 0.5.dp, color = semantic.hairline)

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = AppSpacing.ScreenHorizontal, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                GroupedSurface {
                    MonospaceFieldRow(
                        label = "accessToken",
                        value = item.accessToken,
                        maxCollapsedLines = 4,
                        onCopy = { onCopyField("accessToken", item.accessToken) }
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = semantic.hairline)
                    KeyValueRow(
                        label = "nickname",
                        value = item.nickname,
                        onCopy = { onCopyField("nickname", item.nickname) }
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = semantic.hairline)
                    KeyValueRow(
                        label = "mobile",
                        value = item.mobile,
                        monospaceValue = true,
                        onCopy = { onCopyField("mobile", item.mobile) }
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = semantic.hairline)
                    KeyValueRow(
                        label = "expiresIn",
                        value = "${item.expiresIn}s（剩 ${item.remainingSeconds}s）",
                        monospaceValue = true,
                        onCopy = { onCopyField("expiresIn", item.expiresIn.toString()) }
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = semantic.hairline)
                    KeyValueRow(
                        label = "versionCode",
                        value = item.versionCode.toString(),
                        monospaceValue = true,
                        onCopy = { onCopyField("versionCode", item.versionCode.toString()) }
                    )
                }

                GroupedSurface {
                    MonospaceFieldRow(
                        label = "openid",
                        value = item.openid,
                        emptyPlaceholder = "空",
                        onCopy = { onCopyField("openid", item.openid) }
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = semantic.hairline)
                    MonospaceFieldRow(
                        label = "vivotoken",
                        value = item.vivotoken,
                        emptyPlaceholder = "空",
                        onCopy = { onCopyField("vivotoken", item.vivotoken) }
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = semantic.hairline)
                    MonospaceFieldRow(
                        label = "x-visitor",
                        value = item.xVisitor,
                        emptyPlaceholder = "空",
                        onCopy = { onCopyField("x-visitor", item.xVisitor) }
                    )
                }
            }

            HorizontalDivider(thickness = 0.5.dp, color = semantic.hairline)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.ScreenHorizontal, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onCopyField("KEY=VALUE", item.toKeyValueString()) },
                    shape = RoundedCornerShape(AppRadii.Control),
                    modifier = Modifier
                        .weight(1f)
                        .height(AppSpacing.MinTouchTarget)
                ) {
                    Text("复制 KV")
                }
                Button(
                    onClick = {
                        onCopyField("完整 JSON", item.toJson())
                        onDismiss()
                    },
                    shape = RoundedCornerShape(AppRadii.Control),
                    modifier = Modifier
                        .weight(1f)
                        .height(AppSpacing.MinTouchTarget)
                ) {
                    Text("复制 JSON")
                }
            }
        }
    }
}
