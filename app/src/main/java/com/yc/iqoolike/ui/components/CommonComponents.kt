package com.yc.iqoolike.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yc.iqoolike.ui.theme.AppRadii
import com.yc.iqoolike.ui.theme.AppSpacing
import com.yc.iqoolike.ui.theme.CodeTextStyle
import com.yc.iqoolike.ui.theme.TabularNumberStyle
import com.yc.iqoolike.ui.theme.semanticColors

enum class StatusTone {
    Success, Warning, Error, Info, Neutral
}

@Composable
fun statusDotColor(tone: StatusTone): Color {
    val semantic = MaterialTheme.semanticColors
    return when (tone) {
        StatusTone.Success -> semantic.success
        StatusTone.Warning -> semantic.warning
        StatusTone.Error -> semantic.error
        StatusTone.Info -> semantic.info
        StatusTone.Neutral -> MaterialTheme.colorScheme.onSurfaceVariant
    }
}

@Composable
fun statusContainerColor(tone: StatusTone): Color {
    val semantic = MaterialTheme.semanticColors
    return when (tone) {
        StatusTone.Success -> semantic.successContainer
        StatusTone.Warning -> semantic.warningContainer
        StatusTone.Error -> semantic.errorContainer
        StatusTone.Info -> semantic.infoContainer
        StatusTone.Neutral -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
}

/**
 * 紧凑但触控区达 48dp 的状态圆点胶囊（Linear 风格语义状态指示）。
 */
@Composable
fun StatusDotPill(
    label: String,
    tone: StatusTone,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val dotColor = statusDotColor(tone)
    val bgColor = statusContainerColor(tone)
    val interactionSource = remember { MutableInteractionSource() }

    val clickModifier = if (onClick != null) {
        Modifier
            .minimumInteractiveComponentSize()
            .pressScale(interactionSource)
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
    } else {
        Modifier
    }

    Box(
        modifier = modifier.then(clickModifier),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = bgColor,
            shape = CircleShape,
            border = BorderStroke(0.5.dp, dotColor.copy(alpha = 0.22f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * 统一的分组小标题（不使用大块灰带，靠留白和字重建立秩序）。
 */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailing: String? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (!trailing.isNullOrEmpty()) {
            Text(
                text = trailing,
                style = MaterialTheme.typography.labelSmall.merge(TabularNumberStyle),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

/**
 * 单层 Tonal 分组容器 + 极细 hairline 描边，杜绝卡片套卡片。
 */
@Composable
fun GroupedSurface(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(AppRadii.Card),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(0.5.dp, MaterialTheme.semanticColors.hairline)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            content = content
        )
    }
}

/**
 * 统一的空状态视图。
 */
@Composable
fun EmptyStateView(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(26.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (!actionLabel.isNullOrEmpty() && onAction != null) {
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onAction,
                shape = RoundedCornerShape(AppRadii.Control)
            ) {
                Text(actionLabel)
            }
        }
    }
}

/**
 * 分组容器内的等宽字段行（支持长文本展开、SelectionContainer 局部复制、48dp 复制按钮）。
 */
@Composable
fun MonospaceFieldRow(
    label: String,
    value: String,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier,
    emptyPlaceholder: String = "未获取",
    maxCollapsedLines: Int = 2,
    expandable: Boolean = true
) {
    var expanded by remember(value) { mutableStateOf(false) }
    val isEmpty = value.isEmpty()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (expandable && !isEmpty) {
                    Modifier.clickable { expanded = !expanded }
                } else {
                    Modifier
                }
            )
            .padding(start = AppSpacing.CardPadding, end = 4.dp, top = 6.dp, bottom = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onCopy,
                enabled = !isEmpty,
                modifier = Modifier.size(AppSpacing.MinTouchTarget)
            ) {
                Icon(
                    imageVector = Icons.Outlined.ContentCopy,
                    contentDescription = "复制 $label",
                    modifier = Modifier.size(18.dp),
                    tint = if (isEmpty) {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
        SelectionContainer {
            Text(
                text = if (isEmpty) emptyPlaceholder else value,
                style = if (isEmpty) {
                    MaterialTheme.typography.bodyMedium
                } else {
                    CodeTextStyle
                },
                color = if (isEmpty) {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                maxLines = if (expanded) Int.MAX_VALUE else maxCollapsedLines,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(end = 12.dp)
            )
        }
    }
}

/**
 * 分组容器内的键值行（短字段、tabular numerals）。
 */
@Composable
fun KeyValueRow(
    label: String,
    value: String,
    onCopy: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    monospaceValue: Boolean = false
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onCopy != null && value.isNotEmpty()) {
                    Modifier.clickable(onClick = onCopy)
                } else {
                    Modifier
                }
            )
            .padding(
                start = AppSpacing.CardPadding,
                end = if (onCopy != null) 4.dp else AppSpacing.CardPadding,
                top = 4.dp,
                bottom = 4.dp
            )
            .height(AppSpacing.MinTouchTarget),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            modifier = Modifier.weight(0.42f)
        )
        Text(
            text = value.ifEmpty { "未获取" },
            style = (if (monospaceValue) CodeTextStyle else MaterialTheme.typography.bodyMedium)
                .merge(TabularNumberStyle),
            color = if (value.isEmpty()) {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
            } else {
                MaterialTheme.colorScheme.onSurface
            },
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(0.58f)
        )
        if (onCopy != null) {
            IconButton(
                onClick = onCopy,
                enabled = value.isNotEmpty(),
                modifier = Modifier.size(AppSpacing.MinTouchTarget)
            ) {
                Icon(
                    imageVector = Icons.Outlined.ContentCopy,
                    contentDescription = "复制 $label",
                    modifier = Modifier.size(17.dp),
                    tint = if (value.isEmpty()) {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}
