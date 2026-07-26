package com.tang.prm.feature.people.contacts

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test

/**
 * [computeSwapIndex] 拖拽重排纯逻辑单元测试。
 *
 * 锁定拖拽阈值与索引交换规则，确保后续调整卡片高度或边界判断时有测试拦截。
 */
class ComputeSwapIndexTest {

    private val threshold = 100f
    private val listSize = 5

    @Test
    fun `computeSwapIndex_whenDragDownBeyondThreshold_returnsNextIndex`() {
        val result = computeSwapIndex(
            currentIndex = 2,
            dragOffsetY = 150f, // > threshold
            swapThreshold = threshold,
            listSize = listSize
        )
        assertThat(result).isEqualTo(3)
    }

    @Test
    fun `computeSwapIndex_atLastItem_dragDown_returnsNull`() {
        val result = computeSwapIndex(
            currentIndex = 4, // 最后一项
            dragOffsetY = 150f,
            swapThreshold = threshold,
            listSize = listSize
        )
        assertThat(result).isNull()
    }

    @Test
    fun `computeSwapIndex_whenDragUpBeyondThreshold_returnsPreviousIndex`() {
        val result = computeSwapIndex(
            currentIndex = 2,
            dragOffsetY = -150f, // < -threshold
            swapThreshold = threshold,
            listSize = listSize
        )
        assertThat(result).isEqualTo(1)
    }

    @Test
    fun `computeSwapIndex_atFirstItem_dragUp_returnsNull`() {
        val result = computeSwapIndex(
            currentIndex = 0, // 第一项
            dragOffsetY = -150f,
            swapThreshold = threshold,
            listSize = listSize
        )
        assertThat(result).isNull()
    }

    @Test
    fun `computeSwapIndex_belowThreshold_returnsNull`() {
        val result = computeSwapIndex(
            currentIndex = 2,
            dragOffsetY = 50f, // < threshold
            swapThreshold = threshold,
            listSize = listSize
        )
        assertThat(result).isNull()
    }

    @Test
    fun `computeSwapIndex_exactlyAtThreshold_returnsNull`() {
        // 边界：偏移量恰好等于阈值时不触发交换（使用 > 而非 >=）
        val result = computeSwapIndex(
            currentIndex = 2,
            dragOffsetY = threshold,
            swapThreshold = threshold,
            listSize = listSize
        )
        assertThat(result).isNull()
    }

    @Test
    fun `computeSwapIndex_inEmptyList_returnsNull`() {
        val result = computeSwapIndex(
            currentIndex = 0,
            dragOffsetY = 200f,
            swapThreshold = threshold,
            listSize = 0
        )
        assertThat(result).isNull()
    }

    @Test
    fun `computeSwapIndex_inSingleItemList_returnsNull`() {
        val result = computeSwapIndex(
            currentIndex = 0,
            dragOffsetY = 200f,
            swapThreshold = threshold,
            listSize = 1
        )
        assertThat(result).isNull()
    }
}
