package com.tang.prm.ui.theme.skin

import androidx.compose.runtime.Immutable
import com.tang.prm.domain.model.AppearanceSkin
import com.tang.prm.ui.theme.SkinKnobs
import com.tang.prm.ui.theme.skins.GalleryKnobSchema

/**
 * 皮肤旋钮的声明式描述——设置 UI（SkinKnobSection）据此自动渲染控件，
 * 皮肤不写任何设置界面代码。
 *
 * 皮肤在自身 Token 文件（skins/XxxDesignToken.kt）声明 `List<KnobDef>`，经
 * [AppearanceSkin.knobSchema] 扩展暴露；CLASSIC 声明空列表 → 只渲染瓦片行。
 */
sealed interface KnobDef {
    /** 旋钮键（须与皮肤工厂解析用的常量为同一来源——防止拼写漂移静默回默认）。 */
    val key: String

    /** 设置项标题。 */
    val title: String

    /**
     * 枚举旋钮 → 渲染为 SegmentedToggleButton 多段器。
     *
     * [currentValue] 把「当前值解析」内聚到声明处——SkinKnobSection 在
     * `KnobDef.Enum<*>` 星投影下无法调用 reified 访问器，成员函数消解泛型擦除。
     *
     * 注意：上界必须写全限定 [kotlin.Enum]——本类名 `Enum` 在自身作用域内
     * 会遮蔽 kotlin.Enum，写短名会递归自引用（编译期即暴露）。
     */
    @Immutable
    data class Enum<T : kotlin.Enum<T>>(
        override val key: String,
        override val title: String,
        val options: List<T>,
        val default: T,
    ) : KnobDef {
        /** 当前值解析：脏值/缺键一律回 [default]。 */
        fun currentValue(knobs: SkinKnobs): T =
            knobs.values[key]?.let { raw -> options.firstOrNull { it.name == raw } } ?: default
    }

    /** 布尔旋钮 → 渲染为 Switch。 */
    @Immutable
    data class Flag(
        override val key: String,
        override val title: String,
        val default: Boolean = false,
        val subtitle: String? = null,
    ) : KnobDef
}

/**
 * 皮肤 → 旋钮 Schema 的映射（SSOT，与 toDesignToken 同构的 when 穷举）。
 * 新增皮肤时在此追加分支 + 皮肤文件声明 Schema 列表。
 */
val AppearanceSkin.knobSchema: List<KnobDef>
    get() = when (this) {
        AppearanceSkin.CLASSIC -> emptyList()
        AppearanceSkin.GALLERY -> GalleryKnobSchema
    }
