package com.tang.prm.domain.model

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test

class CardRarityTest {

    // DEAD-5 清理：断言从 getIntimacyLabel/getCardRarityLabel 顶层函数迁移为扩展属性
    // （生产代码的唯一调用形态），函数本体已删除。

    @Test
    fun `cardRarityLabel 0 returns N`() {
        assertThat(0.cardRarityLabel).isEqualTo("N")
    }

    @Test
    fun `cardRarityLabel 14 returns N`() {
        assertThat(14.cardRarityLabel).isEqualTo("N")
    }

    @Test
    fun `cardRarityLabel 15 returns R`() {
        assertThat(15.cardRarityLabel).isEqualTo("R")
    }

    @Test
    fun `cardRarityLabel 39 returns R`() {
        assertThat(39.cardRarityLabel).isEqualTo("R")
    }

    @Test
    fun `cardRarityLabel 40 returns SR`() {
        assertThat(40.cardRarityLabel).isEqualTo("SR")
    }

    @Test
    fun `cardRarityLabel 74 returns SR`() {
        assertThat(74.cardRarityLabel).isEqualTo("SR")
    }

    @Test
    fun `cardRarityLabel 75 returns SSR`() {
        assertThat(75.cardRarityLabel).isEqualTo("SSR")
    }

    @Test
    fun `cardRarityLabel 89 returns SSR`() {
        assertThat(89.cardRarityLabel).isEqualTo("SSR")
    }

    @Test
    fun `cardRarityLabel 90 returns UR`() {
        assertThat(90.cardRarityLabel).isEqualTo("UR")
    }

    @Test
    fun `cardRarityLabel 100 returns UR`() {
        assertThat(100.cardRarityLabel).isEqualTo("UR")
    }

    @Test
    fun `cardRarityLabel negative returns N`() {
        assertThat((-1).cardRarityLabel).isEqualTo("N")
    }

    @Test
    fun `intimacyTier entries has 5 entries`() {
        assertThat(IntimacyTier.entries).hasSize(5)
    }

    @Test
    fun `intimacyTier cardRarityLabels are correct`() {
        assertThat(IntimacyTier.NEW.cardRarity).isEqualTo("N")
        assertThat(IntimacyTier.ACQUAINTANCE.cardRarity).isEqualTo("R")
        assertThat(IntimacyTier.FRIEND.cardRarity).isEqualTo("SR")
        assertThat(IntimacyTier.CLOSE.cardRarity).isEqualTo("SSR")
        assertThat(IntimacyTier.FAMILY.cardRarity).isEqualTo("UR")
    }
}
