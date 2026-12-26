package com.yc.iqoolike.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.yc.iqoolike.ui.components.SectionHeader
import com.yc.iqoolike.ui.components.StatusDotPill
import com.yc.iqoolike.ui.components.StatusTone
import com.yc.iqoolike.ui.components.copyTextToClipboard
import com.yc.iqoolike.ui.components.pressScale
import com.yc.iqoolike.ui.theme.AppRadii
import com.yc.iqoolike.ui.theme.AppSpacing
import com.yc.iqoolike.ui.theme.CodeTextStyle
import com.yc.iqoolike.ui.theme.TabularNumberStyle
import com.yc.iqoolike.ui.theme.semanticColors
import com.yc.iqoolike.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TokenFetchScreen(
    viewModel: MainViewModel,
    scrollState: ScrollState,
    @Suppress("UNUSED_PARAMETER") snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val latestToken by viewModel.latestToken.collectAsState()
    val isFetching by viewModel.isFetching.collectAsState()
    val fetchElapsed by viewModel.fetchElapsedSeconds.collectAsState()
    val isModuleActive by viewModel.isModuleActive.collectAsState()
    val isTargetRunning by viewModel.isTargetRunning.collectAsState()
    val isTargetInstalled by viewModel.isTargetInstalled.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()
    val targetPid by viewModel.targetPid.collectAsState()

    var showMenu by remember { mutableStateOf(false) }
    val hasToken = latestToken?.accessToken?.isNotEmpty() == true

    LaunchedEffect(Unit) {
        viewModel.refreshEnvironmentStatus(context)
    }

    // 返回键可取消正在进行的拉取等待
    BackHandler(enabled = isFetching) {
        viewModel.cancelFetch()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        TopAppBar(
            title = {
                Text(
                    text = "iQOO Token",
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            actions = {
                IconButton(
                    onClick = { viewModel.refreshEnvironmentStatus(context) },
                    modifier = Modifier.size(AppSpacing.MinTouchTarget)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = "刷新环境状态"
                    )
                }
                Box {
                    IconButton(
                        onClick = { showMenu = true },
                        enabled = hasToken,
                        modifier = Modifier.size(AppSpacing.MinTouchTarget)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MoreVert,
                            contentDescription = "导出选项"
                        )
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("复制完整 JSON") },
                            enabled = hasToken,
                            onClick = {
                                showMenu = false
                                latestToken?.let { copyTextToClipboard(context, "JSON", it.toJson()) }
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("复制 KEY=VALUE") },
                            enabled = hasToken,
                            onClick = {
                                showMenu = false
                                latestToken?.let { copyTextToClipboard(context, "KEY=VALUE", it.toKeyValueString()) }
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("仅复制 accessToken") },
                            enabled = hasToken,
                            onClick = {
                                showMenu = false
                                latestToken?.let { copyTextToClipboard(context, "accessToken", it.accessToken) }
                            }
                        )
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(horizontal = AppSpacing.ScreenHorizontal, vertical = AppSpacing.Xs),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.SectionGap)
        ) {
            // 环境状态行（可横向滚动）
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusDotPill(
                    label = if (isModuleActive) "模块已激活" else "待连接",
                    tone = if (isModuleActive) StatusTone.Success else StatusTone.Warning
                )
                StatusDotPill(
                    label = if (isTargetInstalled) "已安装目标" else "未安装目标",
                    tone = if (isTargetInstalled) StatusTone.Info else StatusTone.Error
                )
                StatusDotPill(
                    label = if (isTargetRunning) {
                        if (targetPid > 0) "运行中 · PID $targetPid" else "宿主运行中"
                    } else {
                        "未运行 · 点击拉起"
                    },
                    tone = if (isTargetRunning) StatusTone.Success else StatusTone.Neutral,
                    onClick = { viewModel.launchTargetApp(context) }
                )
            }

            // 未激活说明横幅
            AnimatedVisibility(
                visible = !isModuleActive,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                val semantic = MaterialTheme.semanticColors
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(AppRadii.Card),
                    color = semantic.warningContainer,
                    border = BorderStroke(0.5.dp, semantic.warning.copy(alpha = 0.28f))
                ) {
                    Row(
                        modifier = Modifier.padding(AppSpacing.CardPadding),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WarningAmber,
                            contentDescription = null,
                            tint = semantic.warning,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(20.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "尚未收到宿主心跳信号",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "免 Root 请在 NPatch 中嵌入本模块后启动一次 iQOO 社区；Root 环境请在框架中勾选作用域并重启目标应用。",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // 操作反馈提示条
            AnimatedVisibility(
                visible = statusMessage.isNotEmpty(),
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                val semantic = MaterialTheme.semanticColors
                val isErrorText = statusMessage.contains("超时") || statusMessage.contains("失败")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (isErrorText) semantic.error else MaterialTheme.colorScheme.primary)
                    )
                    Text(
                        text = statusMessage,
                        style = MaterialTheme.typography.bodySmall.merge(TabularNumberStyle),
                        color = if (isErrorText) semantic.error else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // 主内容区
            val token = latestToken
            if (token != null && token.accessToken.isNotEmpty()) {
                HeroTokenCard(
                    token = token,
                    onCopy = { copyTextToClipboard(context, "accessToken", token.accessToken) }
                )

                // 账号与凭证字段分组
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Sm)) {
                    SectionHeader(title = "账号与凭证")
                    GroupedSurface {
                        KeyValueRow(
                            label = "userId",
                            value = token.userId.toString(),
                            onCopy = { copyTextToClipboard(context, "userId", token.userId.toString()) },
                            monospaceValue = true
                        )
                        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.semanticColors.hairline)
                        KeyValueRow(
                            label = "nickname",
                            value = token.nickname,
                            onCopy = { copyTextToClipboard(context, "nickname", token.nickname) }
                        )
                        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.semanticColors.hairline)
                        KeyValueRow(
                            label = "mobile",
                            value = token.mobile,
                            onCopy = { copyTextToClipboard(context, "mobile", token.mobile) },
                            monospaceValue = true
                        )
                        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.semanticColors.hairline)
                        KeyValueRow(
                            label = "expiresIn",
                            value = "${token.expiresIn}s",
                            onCopy = { copyTextToClipboard(context, "expiresIn", token.expiresIn.toString()) },
                            monospaceValue = true
                        )
                        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.semanticColors.hairline)
                        KeyValueRow(
                            label = "versionCode",
                            value = token.versionCode.toString(),
                            onCopy = { copyTextToClipboard(context, "versionCode", token.versionCode.toString()) },
                            monospaceValue = true
                        )
                    }
                }

                // 长字段授权与指纹分组
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Sm)) {
                    SectionHeader(title = "授权与设备指纹", trailing = "点按展开全文")
                    GroupedSurface {
                        MonospaceFieldRow(
                            label = "openid",
                            value = token.openid,
                            emptyPlaceholder = "尚未拦截",
                            onCopy = { copyTextToClipboard(context, "openid", token.openid) }
                        )
                        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.semanticColors.hairline)
                        MonospaceFieldRow(
                            label = "vivotoken",
                            value = token.vivotoken,
                            emptyPlaceholder = "尚未拦截",
                            onCopy = { copyTextToClipboard(context, "vivotoken", token.vivotoken) }
                        )
                        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.semanticColors.hairline)
                        MonospaceFieldRow(
                            label = "x-visitor",
                            value = token.xVisitor,
                            emptyPlaceholder = "尚未拦截",
                            onCopy = { copyTextToClipboard(context, "x-visitor", token.xVisitor) }
                        )
                    }
                }

                Text(
                    text = "快照时间 ${token.formattedTime} · 来源 ${token.source}",
                    style = MaterialTheme.typography.labelSmall.merge(TabularNumberStyle),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            } else {
                EmptyStateView(
                    icon = Icons.Outlined.Key,
                    title = "暂无凭证数据",
                    description = "确认已在 iQOO 社区登录账号，点击下方「立即获取」向宿主进程发起拉取。",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }

        // 固定底部操作栏（不遮挡滚动内容，支持长任务读秒与取消）
        BottomFetchBar(
            isFetching = isFetching,
            elapsedSeconds = fetchElapsed,
            onFetch = {
                if (!isTargetRunning) {
                    viewModel.launchTargetApp(context)
                }
                viewModel.fetchToken(context)
            },
            onCancel = { viewModel.cancelFetch() }
        )
    }
}

@Composable
private fun HeroTokenCard(
    token: TokenModel,
    onCopy: () -> Unit
) {
    val semantic = MaterialTheme.semanticColors
    val (statusLabel, statusTone, barColor) = when {
        token.isExpired -> Triple("已过期", StatusTone.Error, semantic.error)
        token.isExpiringSoon -> Triple("即将过期", StatusTone.Warning, semantic.warning)
        else -> Triple("有效", StatusTone.Success, semantic.success)
    }
    var expanded by remember(token.accessToken) { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(AppRadii.HeroCard),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(0.5.dp, semantic.hairline)
    ) {
        Column(modifier = Modifier.padding(top = 14.dp, bottom = 14.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = AppSpacing.CardPadding, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "accessToken",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    StatusDotPill(label = statusLabel, tone = statusTone)
                }
                IconButton(
                    onClick = onCopy,
                    modifier = Modifier.size(AppSpacing.MinTouchTarget)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = "复制 accessToken",
                        modifier = Modifier.size(19.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 单屏唯一大数字：剩余有效天数
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.CardPadding),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "${token.remainingDays}",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "天剩余",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
                Text(
                    text = "总计 ${(token.expiresIn / 86400).coerceAtLeast(0)} 天",
                    style = MaterialTheme.typography.labelMedium.merge(TabularNumberStyle),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 7.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = { token.progressRatio },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.CardPadding)
                    .height(6.dp)
                    .clip(CircleShape),
                color = barColor,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
            )

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(thickness = 0.5.dp, color = semantic.hairline)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(
                        start = AppSpacing.CardPadding,
                        end = AppSpacing.CardPadding,
                        top = 12.dp
                    )
            ) {
                SelectionContainer {
                    Text(
                        text = token.accessToken,
                        style = CodeTextStyle,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = if (expanded) Int.MAX_VALUE else 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (expanded) "点按收起" else "点按展开完整凭证",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun BottomFetchBar(
    isFetching: Boolean,
    elapsedSeconds: Int,
    onFetch: () -> Unit,
    onCancel: () -> Unit
) {
    val semantic = MaterialTheme.semanticColors
    val interactionSource = remember { MutableInteractionSource() }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column {
            HorizontalDivider(thickness = 0.5.dp, color = semantic.hairline)
            AnimatedContent(
                targetState = isFetching,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "fetchActionBar"
            ) { fetching ->
                if (fetching) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = AppSpacing.ScreenHorizontal, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "等待宿主回传 · ${elapsedSeconds}s",
                            style = MaterialTheme.typography.bodyMedium.merge(TabularNumberStyle),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = onCancel,
                            shape = RoundedCornerShape(AppRadii.Control),
                            modifier = Modifier.height(AppSpacing.MinTouchTarget)
                        ) {
                            Text("取消")
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = AppSpacing.ScreenHorizontal, vertical = 12.dp)
                    ) {
                        Button(
                            onClick = onFetch,
                            interactionSource = interactionSource,
                            shape = RoundedCornerShape(AppRadii.Control),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(AppSpacing.MinTouchTarget)
                                .pressScale(interactionSource)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Download,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "立即获取凭证",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}
