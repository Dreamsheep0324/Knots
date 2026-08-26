package com.tang.prm.ui.theme.decor

import androidx.compose.runtime.Immutable

/**
 * 皮肤装饰能力契约（框架层，DesignToken 第 8 维）。
 *
 * ## 能力契约模式
 * 能力 = 共享组件可应用的视觉装饰开关/强度：
 * - **框架**定义能力集（本 data class）并实现对应 Modifier（DecorModifiers）；
 * - **皮肤**在自身工厂函数（`xxxDesignToken(knobs)`）内将用户旋钮解析为能力值；
 * - **共享组件**经 `applyDecor()` 消费能力，全程不感知具体皮肤。
 *
 * ## 语义纪律
 * - 能力命名**语义中性**（「底纹」非「纸纹」，「印记」非「朱砂印」）——
 *   具体视觉呈现由皮肤内容设计决定，本契约只描述「能做什么」；
 * - Float 强度兼作开关（`0f` = 关闭，`(0, 1]` = 强度）；
 * - 颜色/尺寸等参数细节由 DecorModifiers 从当前语义色派生，
 *   **不在本契约内**——避免能力参数膨胀为第二套 Token 体系；
 * - 初始能力集（texture/screentone/accentMark）为占位语义，
 *   真实皮肤设计期可增删能力（追加字段带默认值，非破坏性演进）。
 *
 * ## 相等性语义（重组失效半径的契约基础）
 * 本类为 data class——[equals] 按结构比较。皮肤工厂解析旋钮时应使用
 * `DesignToken.copy(decor = ...)` 保留其余 7 维实例引用，令装饰旋钮变更
 * 仅失效 `LocalSkinDecor` 的读取方（引用相等短路结构比较），
 * 详见 docs/skin-system-final-design.md §4.11。
 */
@Immutable
data class SkinDecor(
    /** 底纹能力：纹理平铺强度（0 = 关闭）。 */
    val texture: Float = 0f,
    /** 网点半调能力：点阵密度/透明度综合强度（0 = 关闭）。 */
    val screentone: Float = 0f,
    /** 强调印记能力：角标/印章类装饰开关。 */
    val accentMark: Boolean = false,
) {
    companion object {
        /** 全能力关闭——Classic 皮肤恒用此值；也是未提供时的默认态。 */
        val Off: SkinDecor = SkinDecor()
    }
}
