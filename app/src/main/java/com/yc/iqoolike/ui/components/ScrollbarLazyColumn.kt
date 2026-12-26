package com.yc.iqoolike.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * 带右侧可拖拽快速滚动条的 LazyColumn，适用于日志、历史记录等长列表。
 * 仅使用 graphicsLayer alpha/translationY/scaleX 保证 60fps。
 */
@Composable
fun ScrollbarLazyColumn(
    modifier: Modifier = Modifier,
    state: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    minThumbHeight: Dp = 36.dp,
    content: LazyListScope.() -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current

    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }
    var showThumb by remember { mutableStateOf(false) }
    var lastTargetIndex by remember { mutableIntStateOf(-1) }
    var scrollJob by remember { mutableStateOf<Job?>(null) }

    val scrollInfo by remember(state) {
        derivedStateOf {
            val layoutInfo = state.layoutInfo
            val total = layoutInfo.totalItemsCount
            val visibleItems = layoutInfo.visibleItemsInfo
            if (total == 0 || visibleItems.isEmpty()) {
                Triple(false, 0f, 0.2f)
            } else {
                val viewportHeight = (layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset).toFloat()
                    .coerceAtLeast(1f)
                val avgItemHeight = visibleItems.map { it.size }.average().toFloat().coerceAtLeast(1f)
                val estimatedTotalHeight = avgItemHeight * total
                val canScroll = state.canScrollForward || state.canScrollBackward
                val fraction = (visibleItems.first().let {
                    (it.index * avgItemHeight - it.offset) / (estimatedTotalHeight - viewportHeight).coerceAtLeast(1f)
                }).coerceIn(0f, 1f)
                val thumbRatio = (viewportHeight / estimatedTotalHeight.coerceAtLeast(1f)).coerceIn(0.08f, 1f)
                Triple(canScroll, fraction, thumbRatio)
            }
        }
    }

    val (canScroll, listFraction, thumbRatio) = scrollInfo

    LaunchedEffect(state.isScrollInProgress, isDragging, canScroll) {
        if (!canScroll) {
            showThumb = false
        } else if (state.isScrollInProgress || isDragging) {
            showThumb = true
        } else {
            delay(1100L)
            showThumb = false
        }
    }

    val thumbAlpha by animateFloatAsState(
        targetValue = if (showThumb || isDragging) 1f else 0f,
        animationSpec = tween(durationMillis = if (showThumb || isDragging) 140 else 280),
        label = "scrollbarAlpha"
    )
    val thumbWidthScale by animateFloatAsState(
        targetValue = if (isDragging) 2.0f else 1.0f,
        animationSpec = AppMotion.snappySpring(),
        label = "scrollbarScale"
    )

    BoxWithConstraints(modifier = modifier) {
        LazyColumn(
            state = state,
            modifier = Modifier.fillMaxSize(),
            contentPadding = contentPadding,
            verticalArrangement = verticalArrangement,
            content = content
        )

        if (canScroll) {
            val totalTrackHeightPx = with(density) { (maxHeight - 16.dp).toPx().coerceAtLeast(1f) }
            val minThumbPx = with(density) { minThumbHeight.toPx() }
            val thumbHeightPx = (totalTrackHeightPx * thumbRatio).coerceIn(minThumbPx, totalTrackHeightPx * 0.6f)
            val thumbHeightDp = with(density) { thumbHeightPx.toDp() }
            val maxOffsetPx = (totalTrackHeightPx - thumbHeightPx).coerceAtLeast(0f)
            val effectiveFraction = if (isDragging) dragFraction else listFraction
            val totalItems = state.layoutInfo.totalItemsCount

            fun jumpToFraction(rawY: Float) {
                val targetFraction = ((rawY - thumbHeightPx / 2f) / maxOffsetPx.coerceAtLeast(1f)).coerceIn(0f, 1f)
                dragFraction = targetFraction
                val targetIndex = (targetFraction * (totalItems - 1).coerceAtLeast(0)).roundToInt()
                if (targetIndex != lastTargetIndex) {
                    lastTargetIndex = targetIndex
                    scrollJob?.cancel()
                    scrollJob = coroutineScope.launch {
                        state.scrollToItem(targetIndex)
                    }
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    .padding(vertical = 8.dp)
                    .width(26.dp)
                    .pointerInput(totalItems, maxOffsetPx, thumbHeightPx) {
                        detectTapGestures { offset ->
                            showThumb = true
                            jumpToFraction(offset.y)
                        }
                    }
                    .pointerInput(totalItems, maxOffsetPx, thumbHeightPx) {
                        detectVerticalDragGestures(
                            onDragStart = { offset ->
                                isDragging = true
                                showThumb = true
                                lastTargetIndex = -1
                                jumpToFraction(offset.y)
                            },
                            onDragEnd = {
                                isDragging = false
                                lastTargetIndex = -1
                            },
                            onDragCancel = {
                                isDragging = false
                                lastTargetIndex = -1
                            },
                            onVerticalDrag = { change, _ ->
                                change.consume()
                                jumpToFraction(change.position.y)
                            }
                        )
                    }
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 3.dp)
                        .width(4.dp)
                        .height(thumbHeightDp)
                        .graphicsLayer {
                            alpha = thumbAlpha
                            translationY = effectiveFraction * maxOffsetPx
                            scaleX = thumbWidthScale
                            transformOrigin = TransformOrigin(1f, 0.5f)
                        }
                        .background(
                            color = if (isDragging) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                            },
                            shape = CircleShape
                        )
                )
            }
        }
    }
}
