package com.yc.iqoolike.ui.components

import android.animation.ValueAnimator
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

object AppMotion {
    fun <T> snappySpring() = spring<T>(
        dampingRatio = 0.75f,
        stiffness = 900f
    )

    fun <T> fluidSpring() = spring<T>(
        dampingRatio = 0.82f,
        stiffness = 420f
    )

    fun <T> gentleSpring() = spring<T>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow
    )

    fun tabTransition(reducedMotion: Boolean) = if (reducedMotion) {
        fadeIn(tween(80)) togetherWith fadeOut(tween(60))
    } else {
        (fadeIn(tween(180, easing = FastOutSlowInEasing)) +
            scaleIn(
                initialScale = 0.985f,
                animationSpec = tween(180, easing = FastOutSlowInEasing)
            )) togetherWith
            fadeOut(tween(120, easing = FastOutLinearInEasing))
    }
}

@Composable
fun rememberReducedMotion(): Boolean {
    return remember {
        try {
            !ValueAnimator.areAnimatorsEnabled()
        } catch (_: Exception) {
            false
        }
    }
}

@Composable
fun Modifier.pressScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.975f
): Modifier {
    val reducedMotion = rememberReducedMotion()
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reducedMotion) pressedScale else 1f,
        animationSpec = AppMotion.snappySpring(),
        label = "pressScale"
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}
