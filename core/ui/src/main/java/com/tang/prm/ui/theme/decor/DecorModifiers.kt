package com.tang.prm.ui.theme.decor

import androidx.compose.foundation.layout.offset
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.tang.prm.ui.theme.LocalSkinDecor
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * 装饰能力 → Modifier 原语（框架层，实现 [SkinDecor] 契约）。
 *
 * ## 性能红线（Komi 实证——code review 检查项）
 * - **高密度点阵**（网点/半调，绘制调用数 ≈ 面积/单元²，可达数百次）：必须
 *   「单瓦片 ImageBitmap + ImageShader(TileMode.Repeated) 平铺 + drawWithCache」
 *   ——一次 drawRect 替代数百次 drawCircle（逐点循环在弱 GPU 上卡顿滚动）；
 * - **低密度线条**（网格/格纹，调用数 = 边长/单元，数十次以内）：drawBehind
 *   循环 drawLine 即可，无需瓦片化；
 * - 判据：预估绘制调用数 > ~100 必须瓦片化。
 *
 * ## 颜色纪律
 * 工具库不持色值——颜色一律由调用方从当前语义色派生传入（守门合规 +
 * 皮肤无关）。典型派生：`MaterialTheme.colorScheme.onSurface.copy(alpha = intensity)`。
 *
 * ## 绘制层次分工
 * - [decorScreentone] 为**覆盖式**（drawWithContent，内容之上）——不透明卡面
 *   唯一可见路径；
 * - [decorTexture] 为**背衬式**（drawBehind，内容之下）——仅透明底容器可见。
 */
private const val MIN_PX = 1

/** 网点瓦片着色器：单点烘焙 ImageBitmap → ImageShader 平铺（性能红线：禁止逐点循环）。 */
private fun screentoneBrush(color: Color, spacingPx: Float, radiusPx: Float): ShaderBrush {
    val side = spacingPx.roundToInt().coerceAtLeast(MIN_PX)
    val tile = ImageBitmap(side, side)
    Canvas(tile).drawCircle(
        center = Offset(side / 2f, side / 2f),
        radius = radiusPx.coerceAtMost(side / 2f),
        paint = Paint().apply {
            isAntiAlias = true
            this.color = color
        }
    )
    return ShaderBrush(ImageShader(tile, TileMode.Repeated, TileMode.Repeated))
}

/** 网点半调（覆盖式：内容之上叠加——适用于不透明卡面）。[intensity] 兼作透明度。 */
fun Modifier.decorScreentone(color: Color, intensity: Float): Modifier = drawWithCache {
    val brush = screentoneBrush(
        color = color.copy(alpha = intensity.coerceIn(0f, 1f)),
        spacingPx = 5.dp.toPx(),
        radiusPx = 1.1.dp.toPx()
    )
    onDrawWithContent {
        drawContent()
        drawRect(brush)
    }
}

/** 底纹（背衬式：内容之下——仅透明底容器可见，如导航栏/分区背景）。低密度网格族：
 *  drawLine 循环即可（性能红线允许）；若皮肤需要高密度噪点底纹，必须改瓦片着色器。 */
fun Modifier.decorTexture(color: Color, intensity: Float, cell: Dp = 26.dp): Modifier = drawBehind {
    val step = cell.toPx()
    val stroke = 1.dp.toPx()
    var x = 0f
    while (x <= size.width) {
        drawLine(color, Offset(x, 0f), Offset(x, size.height), stroke, alpha = intensity)
        x += step
    }
    var y = 0f
    while (y <= size.height) {
        drawLine(color, Offset(0f, y), Offset(size.width, y), stroke, alpha = intensity)
        y += step
    }
}

/** 延迟偏移 lambda 类型（绘制期读取，避免逐帧重组）。 */
private typealias DrawScopeOffset = androidx.compose.ui.graphics.drawscope.DrawScope.() -> Offset

/** 偏移硬阴影（blur=0 版画投影——扁平皮肤替代弥散阴影的原语）：静态偏移重载。 */
fun Modifier.decorHardShadow(offset: DpOffset, color: Color, shape: Shape): Modifier =
    decorHardShadow(color, shape) { Offset(offset.x.toPx(), offset.y.toPx()) }

/** 偏移硬阴影：延迟偏移重载（绘制 lambda 内读进度——decorPress 塌缩动画的基础）。 */
fun Modifier.decorHardShadow(
    color: Color,
    shape: Shape,
    offset: DrawScopeOffset,
): Modifier = drawBehind {
    val o = offset()
    val outline = shape.createOutline(size, layoutDirection, this)
    translate(o.x, o.y) {
        when (outline) {
            is Outline.Rectangle -> {
                val b = outline.rect
                drawRect(color, topLeft = Offset(b.left, b.top), size = Size(b.width, b.height))
            }
            is Outline.Rounded -> {
                val b = outline.bounds
                drawRoundRect(
                    color,
                    topLeft = Offset(b.left, b.top),
                    size = Size(b.width, b.height),
                    cornerRadius = outline.roundRect.topLeftCornerRadius
                )
            }
            is Outline.Generic -> drawPath(outline.path, color)
        }
    }
}

/**
 * 按压交互原语（Komi InkPress 规格）：
 * 「脸落到影上」——按压时 face 平移 (shadow − pressInset)、硬阴影塌缩至 0；
 * 进度经 [pressProgress] lambda 在 layout/draw 阶段延迟读取（**避免逐帧重组**）。
 *
 * 组件集成契约：调用方自持 interactionSource + animateFloatAsState，
 * 传入 `{ anim.value }`——框架不接管交互源。
 */
fun Modifier.decorPress(
    pressProgress: () -> Float,
    shadow: DpOffset,
    shadowColor: Color,
    shape: Shape,
    pressInset: Dp = 2.dp,
): Modifier = this
    .offset {
        val pp = pressProgress()
        val x = max(shadow.x.toPx() - pressInset.toPx(), 1.dp.toPx())
        val y = max(shadow.y.toPx() - pressInset.toPx(), 1.dp.toPx())
        IntOffset((x * pp).roundToInt(), (y * pp).roundToInt())
    }
    .decorHardShadow(color = shadowColor, shape = shape) {
        // 阴影随按压塌缩至 0（脸落到影上）；未按压时 = 完整偏移
        val pp = pressProgress()
        Offset(shadow.x.toPx() * (1f - pp), shadow.y.toPx() * (1f - pp))
    }

/** 组件便捷入口：读 LocalSkinDecor 能力，颜色从语义色派生。
 *  不收 shape——texture/screentone 均为全区域绘制，无形状剪裁需求。 */
@Composable
fun Modifier.applyDecor(): Modifier {
    val decor = LocalSkinDecor.current
    val tint = MaterialTheme.colorScheme.onSurface      // 能力颜色统一从语义色派生
    return applyDecor(decor, tint)
}

/**
 * 纯函数核心（非 @Composable——零开销断言的可测基础）：
 * Off 直返原实例（零组合开销）；texture 背衬 + screentone 覆盖按需叠加。
 *
 * accentMark 为组合性装饰（角标类），非 Modifier 职责——组件显式读
 * LocalSkinDecor.accentMark 自行渲染（真实皮肤期接入）。
 */
fun Modifier.applyDecor(decor: SkinDecor, tint: Color): Modifier = when {
    decor == SkinDecor.Off -> this
    else -> this
        .let { if (decor.texture > 0f) it.decorTexture(tint, decor.texture) else it }
        .let { if (decor.screentone > 0f) it.decorScreentone(tint, decor.screentone) else it }
}
