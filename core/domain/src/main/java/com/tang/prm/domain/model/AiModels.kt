package com.tang.prm.domain.model

/**
 * AI 模型选项 — 用于 UI 层模型选择列表展示。
 *
 * 从 `:feature:profile` 的 `AiConfigComponents.kt` 迁移至 `:core:domain`，
 * 消除 UI 层持有业务数据（模型 ID、描述）的依赖错乱，并使 ViewModel 可直接引用默认值。
 */
data class ModelOption(
    val id: String,
    val name: String,
    val description: String,
    val tag: String? = null
)

/** DeepSeek 模型列表 — UI 层与 ViewModel 共享的单一数据源 */
val deepseekModels = listOf(
    ModelOption(
        id = AiConfigDefaults.DEFAULT_MODEL_ID,
        name = "DeepSeek V4 Flash",
        description = "快速响应，适合日常解读",
        tag = "推荐"
    ),
    ModelOption(
        id = "deepseek-v4-pro",
        name = "DeepSeek V4 Pro",
        description = "深度推理，适合复杂断卦"
    )
)

/**
 * AI 配置默认值 — 消除 [AiConfigViewModel] 与 UI 层对默认 URL/模型 ID 的硬编码重复。
 *
 * 修改默认值时只需改这一处，所有引用方自动同步。
 */
object AiConfigDefaults {
    const val DEFAULT_BASE_URL = "https://api.deepseek.com"
    const val DEFAULT_MODEL_ID = "deepseek-v4-flash"
}
