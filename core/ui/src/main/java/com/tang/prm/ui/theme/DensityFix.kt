package com.tang.prm.ui.theme

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

/**
 * Compose 密度修复（DPI 统一）。
 *
 * 历史勘误（core:ui 审查 DEAD-1 复盘）：最初被误判为死代码删除——符号扫描把 app 排除在
 * 外部消费者之外，且本文件内部 FixedDensityProvider ↔ DensityFix 互为唯一引用造成"整文件死"假象。
 * 实际 MainActivity 一直在用 FixedDensityProvider 包裹应用根。已恢复并保留。
 *
 * 作用：以物理 DPI 计算统一 density（钳制 1.5-3.5）替代设备出厂 density，
 * 使同一 dp 值在不同设备上呈现一致物理尺寸；fontScale 钳制 0.85-2.0 防大字体破坏布局。
 */
object DensityFix {

    private const val DPI_BASELINE = 160f
    private const val DENSITY_FALLBACK = 2.75f
    private const val DENSITY_MIN = 1.5f
    private const val DENSITY_MAX = 3.5f
    private const val DENSITY_SAFE_MIN = 1.0f
    private const val DENSITY_SAFE_MAX = 4.0f
    private const val FONT_SCALE_MIN = 0.85f
    private const val FONT_SCALE_MAX = 2.0f

    fun calculateUnifiedDensity(context: Context): Float {
        val metrics = context.resources.displayMetrics
        val xdpi = metrics.xdpi
        val ydpi = metrics.ydpi

        if (!xdpi.isFinite() || xdpi <= 0f || !ydpi.isFinite() || ydpi <= 0f) {
            return metrics.density.coerceIn(DENSITY_SAFE_MIN, DENSITY_SAFE_MAX)
        }

        val physicalDpi = (xdpi + ydpi) / 2f
        val calculatedDensity = physicalDpi / DPI_BASELINE

        if (!calculatedDensity.isFinite() || calculatedDensity <= 0f) {
            return metrics.density.coerceIn(DENSITY_SAFE_MIN, DENSITY_SAFE_MAX)
        }

        return calculatedDensity.coerceIn(DENSITY_MIN, DENSITY_MAX)
    }

    fun createFixedDensity(context: Context): Density {
        val metrics = context.resources.displayMetrics
        val systemDensity = metrics.density

        if (systemDensity <= 0f || !systemDensity.isFinite()) {
            return Density(density = DENSITY_FALLBACK, fontScale = 1.0f)
        }

        val unifiedDensity = calculateUnifiedDensity(context)
        val fontScale = if (systemDensity > 0f) {
            (metrics.scaledDensity / systemDensity).coerceIn(FONT_SCALE_MIN, FONT_SCALE_MAX)
        } else {
            1.0f
        }

        return Density(
            density = unifiedDensity,
            fontScale = fontScale
        )
    }
}

@Composable
fun FixedDensityProvider(
    context: Context,
    content: @Composable () -> Unit
) {
    val fixedDensity = remember(context) {
        runCatching { DensityFix.createFixedDensity(context) }
            .getOrElse { Density(density = context.resources.displayMetrics.density.coerceIn(1.0f, 4.0f), fontScale = 1.0f) }
    }

    CompositionLocalProvider(
        LocalDensity provides fixedDensity,
        content = content
    )
}
