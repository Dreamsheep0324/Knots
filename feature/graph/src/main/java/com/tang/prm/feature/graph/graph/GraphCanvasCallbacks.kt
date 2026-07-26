package com.tang.prm.feature.graph.graph

/**
 * GraphCanvas 的 9 个手势回调封装。
 *
 * 提取目的：将 GraphCanvas 主函数的 22 个参数降至 13 个，
 * 新增手势只需扩展本数据类，不需修改 GraphCanvas 函数签名。
 *
 * @param onNodeClick 节点点击（含事件节点）
 * @param onNodeLongPress 节点长按（编辑模式下触发连线）
 * @param onNodeDrag 节点拖拽中
 * @param onNodeDragEnd 节点拖拽结束
 * @param onCanvasPan 画布平移
 * @param onCanvasZoom 画布缩放
 * @param onEdgeTap 边点击
 * @param onEdgeLongPress 边长按（删除关系）
 * @param onCanvasClick 画布空白点击（清除选中）
 */
data class GraphCanvasCallbacks(
    val onNodeClick: (Long) -> Unit,
    val onNodeLongPress: (Long) -> Unit,
    val onNodeDrag: (Long, Float, Float) -> Unit,
    val onNodeDragEnd: (Long) -> Unit,
    val onCanvasPan: (Float, Float) -> Unit,
    val onCanvasZoom: (Float, Float, Float) -> Unit,
    val onEdgeTap: (Long) -> Unit,
    val onEdgeLongPress: (Long) -> Unit,
    val onCanvasClick: () -> Unit
)
