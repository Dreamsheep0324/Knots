package com.tang.prm.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.tang.prm.domain.model.AppearanceSkin
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalColorToken
import com.tang.prm.ui.theme.tokens.LocalElevationToken
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalSpacingToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken
import com.tang.prm.ui.theme.tokens.SemanticColors

private const val TAG = "TangTheme"

/**
 * 递归解包 [ContextWrapper]，从任意包装上下文（如 Popup / Dialog / ContextThemeWrapper）
 * 中取出最底层的 [Activity]。返回 null 表示当前上下文不依附于任何 Activity，
 * 此时不应操作窗口属性。
 */
private fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * 语义色 CompositionLocal（兼容现有 Color.kt getter）。
 *
 * 由 [TangTheme] 根据 darkTheme 选择注入（ColorToken.semanticsLight / semanticsDark）。
 * feature 层不直接读此 Local，统一经 Color.kt 的 @Composable getter 使用。
 */
val LocalSemanticColors = staticCompositionLocalOf<SemanticColors> {
    error("SemanticColors 未提供，请在 TangTheme 内包装")
}

/**
 * 应用根主题。
 *
 * 根据 [darkTheme]（明暗）和 [skin]（皮肤）组合注入 7 维度 DesignToken。
 *
 * @param darkTheme 是否深色模式
 * @param skin UI 外观皮肤（默认 CLASSIC）
 * @param content 子内容
 */
@Composable
fun TangTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    skin: AppearanceSkin = AppearanceSkin.CLASSIC,
    content: @Composable () -> Unit
) {
    val token = skin.toDesignToken()
    val colorScheme = if (darkTheme) token.colors.darkScheme else token.colors.lightScheme
    val semantics = if (darkTheme) token.colors.semanticsDark else token.colors.semanticsLight
    val intimacyColors = if (darkTheme) token.colors.intimacyDark else token.colors.intimacyLight
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context.findActivity()
            if (activity == null) {
                Log.w(TAG, "当前上下文不依附于 Activity，跳过状态栏配置")
                return@SideEffect
            }
            val window = activity.window
            window.statusBarColor = android.graphics.Color.TRANSPARENT
            window.navigationBarColor = android.graphics.Color.TRANSPARENT
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(
        // 7 维度 Token
        LocalColorToken provides token.colors,
        LocalShapeToken provides token.shapes,
        LocalTypographyToken provides token.typography,
        LocalMotionToken provides token.motion,
        LocalElevationToken provides token.elevation,
        LocalBorderToken provides token.borders,
        LocalSpacingToken provides token.spacing,
        // 颜色子维度（兼容现有 LocalIntimacyColors / LocalSemanticColors）
        LocalSemanticColors provides semantics,
        LocalIntimacyColors provides intimacyColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = token.typography.toMaterialTypography(),
            shapes = TangShapes,
            content = content
        )
    }
}

object DialogDefaults {
    val containerColor: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.surface
    val shape = RoundedCornerShape(Dimens.cornerXl)
}
