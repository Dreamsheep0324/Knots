package com.tang.prm.ui.animation.primitives

import androidx.compose.animation.core.RepeatMode
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import com.tang.prm.ui.animation.core.rememberPausableInfiniteFloatLoop

@Composable
fun rememberBreathingPulse(
    minAlpha: Float = LocalMotionToken.current.alphaDim,
    maxAlpha: Float = LocalMotionToken.current.alphaFull,
    cycleDuration: Int = LocalMotionToken.current.cycleSlow,
    easing: androidx.compose.animation.core.Easing = LocalMotionToken.current.easingEmphasis
): State<Float> {
    return rememberPausableInfiniteFloatLoop(
        initialValue = minAlpha,
        targetValue = maxAlpha,
        durationMillis = cycleDuration,
        easing = easing,
        repeatMode = RepeatMode.Reverse,
        label = "BreathingPulse"
    )
}

@Composable
fun rememberBlinkingAlpha(
    onDuration: Int = 530,
    offDuration: Int = 530
): State<Float> {
    val totalCycle = onDuration + offDuration
    val phase = rememberPausableInfiniteFloatLoop(
        initialValue = 0f,
        targetValue = totalCycle.toFloat(),
        durationMillis = totalCycle,
        easing = LocalMotionToken.current.easingLinear,
        repeatMode = RepeatMode.Restart,
        label = "BlinkingAlpha"
    )
    // 用 derivedStateOf 替代 produceState(key1 = phase.value)，
    // 避免每帧重建协程；derivedStateOf 自动追踪 phase 变化
    return remember {
        derivedStateOf {
            val currentPhase = phase.value % totalCycle
            if (currentPhase < onDuration) 1f else 0f
        }
    }
}

@Composable
fun rememberFadePulse(
    cycleDuration: Int = LocalMotionToken.current.cycleNormal
): State<Float> {
    return rememberPausableInfiniteFloatLoop(
        initialValue = 0f,
        targetValue = 1f,
        durationMillis = cycleDuration,
        easing = LocalMotionToken.current.easingEmphasis,
        repeatMode = RepeatMode.Reverse,
        label = "FadePulse"
    )
}
