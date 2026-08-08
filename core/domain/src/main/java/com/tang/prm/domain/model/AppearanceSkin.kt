package com.tang.prm.domain.model

/**
 * UI 外观皮肤枚举（与 [ThemeMode] 明暗模式正交）。
 *
 * 皮肤决定整套 UI 风格（颜色 + 形状 + 字体 + 动效 + elevation + 边框 + 间距），
 * 明暗模式仅决定明暗。两者组合产生 4 种视觉态。
 *
 * 新增皮肤时：
 * 1. 在此枚举追加一项
 * 2. 在 core/ui/theme/skins/ 新增对应 DesignToken 实例
 * 3. 在 [com.tang.prm.ui.theme.toDesignToken] 的 when 分支追加
 *
 * 编译器通过 when 穷举保证皮肤完整性。
 */
enum class AppearanceSkin(val label: String) {
    CLASSIC("经典"),
    GALLERY("画廊")
}
