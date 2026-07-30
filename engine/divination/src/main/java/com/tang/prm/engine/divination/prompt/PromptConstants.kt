package com.tang.prm.engine.divination.prompt

/**
 * 提示词构建模块的共享常量。
 *
 * 避免在 [MeihuaPromptBuilder] 与 [LiuyaoPromptBuilder] 中重复定义相同的爻位名称等常量。
 */
internal object PromptConstants {
    /** 爻位名称（初爻到上爻），用于提示词中逐爻描述。 */
    val YAO_POSITION_NAMES = listOf("初", "二", "三", "四", "五", "上")
}
