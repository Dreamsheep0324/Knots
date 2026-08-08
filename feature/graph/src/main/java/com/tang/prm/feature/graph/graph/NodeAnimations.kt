package com.tang.prm.feature.graph.graph

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.State
import com.tang.prm.ui.theme.tokens.LocalMotionToken

/**
 * 节点光晕系统共享动画状态。
 *
 * 提取自 NodeComposable（GraphCanvas）与 GalaxyNodeComposable（GalaxyCanvas）的
 * 完全相同动画参数。两处调用方均通过 [rememberNodeAnimations] 复用，
 * 传入不同 [labelPrefix] 区分（"node" vs "galaxy"），避免 Compose 动画 label 冲突。
 *
 * 4 类动画：
 * 1. breathAlpha：高 tier 呼吸光晕，alpha 在 0.2~0.55 间正弦呼吸（[BREATH_DURATION_MS] ms）
 * 2. pulseScale：'我'节点金色脉冲光环 scale，1→1.8 扩散（[PULSE_DURATION_MS] ms）
 * 3. pulseAlpha：'我'节点金色脉冲光环 alpha，0.6→0 渐隐（[PULSE_DURATION_MS] ms）
 * 4. ringRotation：选中节点旋转双色环 rotation，0→360°（[RING_ROTATION_DURATION_MS] ms）
 *
 * @param labelPrefix 动画 label 前缀（如 "node" / "galaxy"），避免跨 Composable label 冲突
 */
data class NodeAnimations(
    val breathAlpha: State<Float>,
    val pulseScale: State<Float>,
    val pulseAlpha: State<Float>,
    val ringRotation: State<Float>
)

/**
 * 节点动画时长常量（毫秒）。
 *
 * 集中定义避免 GraphCanvas 与 GalaxyCanvas 调参时漏改；
 * 两处均通过 [rememberNodeAnimations] 引用本常量，确保动画时长始终一致。
 */
// Phase3-Custom: 2200ms 非标准循环档位（cycleNormal=1500, cycleSlow=3000）
internal const val BREATH_DURATION_MS = 2200
// Phase3-Custom: 1800ms 非标准循环档位（cycleNormal=1500, cycleSlow=3000）
internal const val PULSE_DURATION_MS = 1800
// Phase3-Custom: 2800ms 非标准循环档位（cycleNormal=1500, cycleSlow=3000）
internal const val RING_ROTATION_DURATION_MS = 2800

@Composable
fun rememberNodeAnimations(labelPrefix: String): NodeAnimations {
    val motion = LocalMotionToken.current
    // 1. 高 tier(FAMILY/CLOSE) 呼吸光晕
    val breathTransition = rememberInfiniteTransition(label = "${labelPrefix}_breath")
    val breathAlpha = breathTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = BREATH_DURATION_MS, easing = motion.easingStandard),
            repeatMode = RepeatMode.Reverse
        ),
        label = "${labelPrefix}_breath_alpha"
    )

    // 2. '我'节点金色脉冲光环 scale
    val pulseTransition = rememberInfiniteTransition(label = "${labelPrefix}_pulse")
    val pulseScale = pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = PULSE_DURATION_MS, easing = motion.easingLinear),
            repeatMode = RepeatMode.Restart
        ),
        label = "${labelPrefix}_pulse_scale"
    )

    // 3. '我'节点金色脉冲光环 alpha
    val pulseAlpha = pulseTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = PULSE_DURATION_MS, easing = motion.easingLinear),
            repeatMode = RepeatMode.Restart
        ),
        label = "${labelPrefix}_pulse_alpha"
    )

    // 4. 选中节点旋转双色环 rotation
    val ringTransition = rememberInfiniteTransition(label = "${labelPrefix}_ring")
    val ringRotation = ringTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = RING_ROTATION_DURATION_MS, easing = motion.easingLinear),
            repeatMode = RepeatMode.Restart
        ),
        label = "${labelPrefix}_ring_rotation"
    )

    return remember(breathAlpha, pulseScale, pulseAlpha, ringRotation) {
        NodeAnimations(breathAlpha, pulseScale, pulseAlpha, ringRotation)
    }
}
