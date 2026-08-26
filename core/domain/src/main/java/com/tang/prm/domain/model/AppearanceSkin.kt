package com.tang.prm.domain.model

/**
 * UI 外观皮肤枚举（与 [ThemeMode] 明暗模式正交）。
 *
 * 皮肤决定整套 UI 风格（颜色 + 形状 + 字体 + 动效 + elevation + 边框 + 间距 + 装饰能力），
 * 明暗模式仅决定明暗。两者组合产生视觉态矩阵。
 *
 * ## 新增皮肤 SOP（完整清单见 docs/skin-system-final-design.md 附录 A）
 * 1. 在此枚举追加一项（含 [label]）
 * 2. 在 core/ui/theme/skins/ 新增 Token 值表 + `xxxDesignToken(knobs)` 工厂 + 旋钮 Schema
 * 3. 在 [com.tang.prm.ui.theme.toDesignToken] 的 when 分支追加
 * 4. SkinTileContent 追加预览分支 + 档位快照/失效半径测试
 *
 * 编译器通过 when 穷举保证皮肤完整性。
 *
 * ## 改名迁移（[fromName]）
 * 皮肤更名或被替换时，在 [LEGACY_MIGRATION] 追加 `"旧名" -> 新枚举` 映射，
 * 存量用户 DataStore 中的旧持久值即可无缝迁移——不追加映射则旧值回退 [CLASSIC]。
 * 每次追加映射必须同步补充 [fromName] 单测（AppearanceSkinTest）。
 */
enum class AppearanceSkin(val label: String) {
    CLASSIC("经典"),
    GALLERY("画廊");

    companion object {

        /**
         * 皮肤改名/替换的历史映射表。
         *
         * - 键 = 已不存在于枚举中的历史持久化名字（DataStore `appearance_skin` 的残留值）
         * - 值 = 该历史皮肤语义上的继任者
         *
         * 当前为空——机制先行，首次真实皮肤替换 GALLERY 时追加第一条。
         */
        private val LEGACY_MIGRATION: Map<String, AppearanceSkin> = emptyMap()

        /**
         * 持久化名 → 皮肤的解析（唯一入口，data 层不得直接 valueOf）。
         *
         * 解析顺序：当前枚举名 → [LEGACY_MIGRATION] 历史映射 → [CLASSIC] 兜底。
         * null（用户从未设置）与未知脏值（理论上不可能出现）均回退 [CLASSIC]，
         * 与旧行为兼容——保证任何存量数据升级后都有确定的视觉态。
         */
        fun fromName(name: String?): AppearanceSkin =
            entries.firstOrNull { it.name == name }
                ?: name?.let { LEGACY_MIGRATION[it] }
                ?: CLASSIC
    }
}
