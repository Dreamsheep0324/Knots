package com.tang.prm.feature.graph.graph

/**
 * 边渲染上下文：聚合跨 [drawEdgeLine] / [drawSelectedEdgeGlow] 共享的视口与节点尺寸参数。
 *
 * 抽出 data class 的目的：
 * - 消除 [drawEdgeLine] 的 9 参 LongParameterList（降至 3 参：edge + nodeIndex + ctx）
 * - 让 [drawSelectedEdgeGlow] 与 [drawEdgeLine] 共用同一组尺寸参数，避免签名漂移
 */
internal data class EdgeRenderContext(
    val viewport: GraphViewport,
    val selectedNodeId: Long?,
    val selectedEdgeId: Long?,
    val flowPhase: Float,
    val nodeRadiusPx: Float,
    val selfNodeRadiusPx: Float,
    val eventNodeRadiusPx: Float
)
