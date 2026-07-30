package com.tang.prm.domain.divination.model

/**
 * Domain-level divination record model.
 * Independent of the engine module, following Dependency Inversion Principle.
 * The data layer maps between this and the engine's serialized JSON representation.
 */
data class DivinationRecord(
    val id: Long = 0,
    val method: String,
    val question: String,
    val resultJson: String,
    val createdAt: Long,
    val aiAnalysis: String = ""
)
