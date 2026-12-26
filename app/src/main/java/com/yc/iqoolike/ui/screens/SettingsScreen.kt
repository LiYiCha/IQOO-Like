package com.yc.iqoolike.ui.screens

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.yc.iqoolike.BuildConfig
import com.yc.iqoolike.ui.components.GroupedSurface
import com.yc.iqoolike.ui.components.SectionHeader
import com.yc.iqoolike.ui.components.StatusDotPill
import com.yc.iqoolike.ui.components.StatusTone
import com.yc.iqoolike.ui.theme.AppRadii
import com.yc.iqoolike.ui.theme.AppSpacing
import com.yc.iqoolike.ui.theme.TabularNumberStyle
import com.yc.iqoolike.ui.theme.semanticColors
import com.yc.iqoolike.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    scrollState: ScrollState,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isModuleActive by viewModel.isModuleActive.collectAsState()
    val isTargetRunning by viewModel.isTargetRunning.collectAsState()
    val isTargetInstalled by viewModel.isTargetInstalled.collectAsState()
    val targetPid by viewModel.targetPid.collectAsState()
    val isBypassSignatureEnabled by viewModel.isBypassSignatureEnabled.collectAsState()
    val semantic = MaterialTheme.semanticColors

    var showRiskDialog by remember { mutableStateOf(false) }

    val transparentListColors = ListItemDefaults.colors(
        containerColor = Color.Transparent,
        headlineColor = MaterialTheme.colorScheme.onSurface,
        supportingColor = MaterialTheme.colorScheme.onSurfaceVariant,
        trailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        TopAppBar(
            title = {
                Text(
                    text = "设置与诊断",
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1
                )
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(horizontal = AppSpacing.ScreenHorizontal, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.SectionGap)
        ) {
            // 模块身份头
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(AppRadii.Control))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Memory,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "iQOO Token",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "v${BuildConfig.VERSION_NAME} · Build ${BuildConfig.VERSION_CODE}",
                        style = MaterialTheme.typography.bodySmall.merge(TabularNumberStyle),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusDotPill(
                    label = if (isModuleActive) "已加载" else "待连接",
                    tone = if (isModuleActive) StatusTone.Success else StatusTone.Warning
                )
            }

            // 防崩与兼容配置
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Sm)) {
                SectionHeader(title = "防崩与兼容配置", trailing = "首顺位生效")
                GroupedSurface {
                    ListItem(
                        colors = transparentListColors,
                        headlineContent = { Text("绕过启动系统签名校验") },
                        supportingContent = {
                            Text("模拟 vivo 系统签名并阻断 Observer 异常，避免重签或虚拟机启动闪退")
                        },
                        trailingContent = {
                            Switch(
                                checked = isBypassSignatureEnabled,
                                onCheckedChange = { viewModel.setBypassSignatureEnabled(it) }
                            )
                        }
                    )
                }
            }

            // 抓取配置（仅展示真实生效状态，不放置未接线假开关）
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Sm)) {
                SectionHeader(title = "抓取配置")
                GroupedSurface {
                    ListItem(
                        colors = transparentListColors,
                        headlineContent = { Text("宿主本地快照持久化") },
                        supportingContent = { Text("拦截成功后在宿主 filesDir 写入 JSON 副本") },
                        trailingContent = {
                            Text(
                                text = "默认开启",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    )
                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = semantic.hairline,
                        modifier = Modifier.padding(horizontal = AppSpacing.CardPadding)
                    )
                    ListItem(
                        colors = transparentListColors,
                        headlineContent = { Text("广播超时时间") },
                        supportingContent = { Text("等待宿主进程回传凭证的最长时间") },
                        trailingContent = {
                            Text(
                                text = "15 秒",
                                style = MaterialTheme.typography.labelLarge.merge(TabularNumberStyle),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    )
                }
            }

            // 环境与诊断
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Sm)) {
                SectionHeader(title = "环境与诊断")
                GroupedSurface {
                    ListItem(
                        colors = transparentListColors,
                        headlineContent = { Text("Hook 框架支持") },
                        supportingContent = { Text("libxposed (API 100+) 与经典 API 82 双栈") },
                        trailingContent = {
                            StatusDotPill(
                                label = if (isModuleActive) "已激活" else "未激活",
                                tone = if (isModuleActive) StatusTone.Success else StatusTone.Error
                            )
                        }
                    )
                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = semantic.hairline,
                        modifier = Modifier.padding(horizontal = AppSpacing.CardPadding)
                    )
                    ListItem(
                        colors = transparentListColors,
                        headlineContent = { Text("目标应用") },
                        supportingContent = {
                            val detail = when {
                                !isTargetInstalled -> "com.iqoo.bbs 未安装"
                                isTargetRunning && targetPid > 0 -> "com.iqoo.bbs 运行中 · PID $targetPid"
                                isTargetRunning -> "com.iqoo.bbs 进程存活中"
                                else -> "com.iqoo.bbs 尚未运行"
                            }
                            Text(
                                text = detail,
                                style = MaterialTheme.typography.bodySmall.merge(TabularNumberStyle)
                            )
                        },
                        trailingContent = {
                            IconButton(
                                onClick = { viewModel.launchTargetApp(context) },
                                enabled = isTargetInstalled,
                                modifier = Modifier.size(AppSpacing.MinTouchTarget)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                                    contentDescription = "拉起 iQOO 社区"
                                )
                            }
                        }
                    )
                }
            }

            // 关于
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Sm)) {
                SectionHeader(title = "关于")
                GroupedSurface {
                    ListItem(
                        colors = transparentListColors,
                        headlineContent = { Text("安全与隐私说明") },
                        supportingContent = { Text("凭证数据仅保存在设备本地，无远程回传") },
                        trailingContent = {
                            Icon(
                                imageVector = Icons.Outlined.ChevronRight,
                                contentDescription = null
                            )
                        },
                        modifier = Modifier.clickable { showRiskDialog = true }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showRiskDialog) {
        AlertDialog(
            onDismissRequest = { showRiskDialog = false },
            icon = { Icon(Icons.Outlined.Security, contentDescription = null) },
            title = { Text("安全与机制说明") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "1. 本模块在宿主 com.iqoo.bbs 进程中拦截系统鉴权调用以完成静默换票，无需在界面输入账号密码。",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "2. 提取的全部凭证仅通过显式本地广播传递并存储在设备内部缓存，不包含任何远程上报。",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "3. 请妥善保管 accessToken 与 vivotoken，避免泄漏给他人。",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showRiskDialog = false }) {
                    Text("了解并关闭")
                }
            }
        )
    }
}
