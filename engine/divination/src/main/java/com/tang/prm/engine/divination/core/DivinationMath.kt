package com.tang.prm.engine.divination.core

/**
 * 占卜数值计算公共工具。
 *
 * 统一梅易、外应等模块中重复的模运算实现，避免多处独立维护相同逻辑。
 */
internal object DivinationMath {

    /**
     * 模运算，结果范围为 1..[mod]（而非 0..[mod]-1）。
     *
     * 例如：`mod1(6, 6) = 6`，`mod1(7, 6) = 1`，`mod1(8, 8) = 8`。
     * 用于占卜中"上卦索引/动爻位置"等 1-based 的循环计数。
     */
    fun mod1(value: Int, mod: Int): Int {
        val r = value % mod
        return if (r == 0) mod else r
    }
}
