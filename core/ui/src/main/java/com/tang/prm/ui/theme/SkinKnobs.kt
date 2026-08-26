package com.tang.prm.ui.theme

/**
 * 皮肤旋钮的类型化只读视图。
 *
 * 持久层（SkinSettingsRepository）存储 `Map<String, String>`；本值类把它包装为
 * 皮肤工厂可用的类型化访问器——**脏值/null/缺键一律回皮肤声明的默认值**
 * （fromName 同款兜底哲学），旋钮损坏永不致崩、只回默认态。
 *
 * @JvmInline value class：零装箱开销传递；DataStore 首发射前的空窗期由
 * [Empty] 承担（工厂以默认旋钮值渲染，发射后重组为持久值）。
 */
@JvmInline
value class SkinKnobs(val values: Map<String, String> = emptyMap()) {

    /** 枚举旋钮：值须为枚举 name（持久层约定），不匹配/缺键回 [default]。 */
    inline fun <reified T : Enum<T>> enum(key: String, default: T): T =
        enumValues<T>().firstOrNull { it.name == values[key] } ?: default

    /** 布尔旋钮：值须为 "true"/"false"（toBooleanStrictOrNull），其余回 [default]。 */
    fun flag(key: String, default: Boolean = false): Boolean =
        values[key]?.toBooleanStrictOrNull() ?: default

    companion object {
        /** 空旋钮（DataStore 未加载/皮肤无旋钮）——一切访问回默认值。 */
        val Empty: SkinKnobs = SkinKnobs()
    }
}
