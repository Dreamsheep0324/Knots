package com.tang.prm.ui.theme.tokens

import androidx.compose.animation.core.DurationBasedAnimationSpec
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * 动效令牌（时长 + 缓动 + 弹簧）。
 *
 * 收编原 AnimationTokens 全部档位（已退役）+ 44 处硬编码 tween/spring。
 * 皮肤可差异化动效风格（如 Classic 用 FastOutSlowIn，Gallery 用 Linear）。
 */
data class MotionToken(
    // ── 时长档位（ms） ──────────────────────────────────
    val durationInstant: Int,      // 150
    val durationFast: Int,         // 300
    val durationMedium: Int,       // 500
    val durationSlow: Int,         // 800
    val durationXSlow: Int,        // 1200
    // ── 循环周期（ms） ──────────────────────────────────
    val cycleFast: Int,            // 600
    val cycleNormal: Int,          // 1500
    val cycleSlow: Int,            // 3000
    val cycleAmbient: Int,         // 8000
    // ── 缓动曲线 ────────────────────────────────────────
    val easingStandard: Easing,
    val easingExit: Easing,
    val easingEmphasis: Easing,
    val easingLinear: Easing,
    // ── Alpha 档位 ──────────────────────────────────────
    val alphaFaint: Float,
    val alphaSubtle: Float,
    val alphaDim: Float,
    val alphaHalf: Float,
    val alphaVisible: Float,
    val alphaStrong: Float,
    val alphaFull: Float,
    // ── 预组合 AnimationSpec（替代散落的 tween(N)） ────
    val fast: DurationBasedAnimationSpec<Float>,
    val medium: DurationBasedAnimationSpec<Float>,
    val slow: DurationBasedAnimationSpec<Float>,
    val springDefault: FiniteAnimationSpec<Float>,
    val springBouncy: FiniteAnimationSpec<Float>
)

val LocalMotionToken = staticCompositionLocalOf<MotionToken> {
    error("MotionToken 未提供")
}

/** 便捷构建 tween（皮肤实例填充时使用，避免重复 import） */
fun tokenTween(durationMs: Int, easing: Easing): DurationBasedAnimationSpec<Float> =
    tween(durationMs, easing = easing)
