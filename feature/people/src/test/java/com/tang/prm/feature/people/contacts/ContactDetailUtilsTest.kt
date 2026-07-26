package com.tang.prm.feature.people.contacts

import com.google.common.truth.Truth.assertThat
import com.tang.prm.domain.model.AnniversaryType
import com.tang.prm.domain.model.CustomCategory
import com.tang.prm.domain.model.CustomType
import com.tang.prm.domain.model.Event
import com.tang.prm.domain.model.EventType
import com.tang.prm.domain.model.Gift
import com.tang.prm.ui.theme.AnniversaryBirthday
import com.tang.prm.ui.theme.SignalAmber
import com.tang.prm.ui.theme.SignalPurple
import org.junit.jupiter.api.Test

/**
 * [ContactDetailUtils] 三个纯函数的单元测试。
 *
 * 覆盖 resolveEventCustomType（4 分支）、Gift.direction()（2 分支）、
 * AnniversaryType.accentColor（3 分支）—— 全部为无副作用纯逻辑，单测成本最低。
 */
class ContactDetailUtilsTest {

    // ─────────────────────────────────────────────────────────────
    // resolveEventCustomType
    // ─────────────────────────────────────────────────────────────

    @Test
    fun `resolveEventCustomType_nonOtherType_matchesByKeyFirst`() {
        val event = Event(id = 1, type = EventType.MEETUP, title = "见面", time = 0L)
        val eventTypes = listOf(
            CustomType(id = 1, category = CustomCategory.EVENT_TYPE, name = "见面显示名", key = "MEETUP"),
            CustomType(id = 2, category = CustomCategory.EVENT_TYPE, name = "MEETUP", key = "OTHER_KEY")
        )
        val result = resolveEventCustomType(event, eventTypes)
        assertThat(result).isNotNull()
        assertThat(result?.id).isEqualTo(1L) // key 匹配优先
    }

    @Test
    fun `resolveEventCustomType_nonOtherType_fallsBackToName_whenKeyNotFound`() {
        val event = Event(id = 1, type = EventType.MEETUP, title = "见面", time = 0L)
        val eventTypes = listOf(
            CustomType(id = 2, category = CustomCategory.EVENT_TYPE, name = "MEETUP", key = "OTHER_KEY")
        )
        val result = resolveEventCustomType(event, eventTypes)
        assertThat(result).isNotNull()
        assertThat(result?.id).isEqualTo(2L) // key 无匹配时按 name 兜底
    }

    @Test
    fun `resolveEventCustomType_nonOtherType_returnsNull_whenNoMatch`() {
        val event = Event(id = 1, type = EventType.MEETUP, title = "见面", time = 0L)
        val eventTypes = listOf(
            CustomType(id = 1, category = CustomCategory.EVENT_TYPE, name = "其他", key = "DINING")
        )
        val result = resolveEventCustomType(event, eventTypes)
        assertThat(result).isNull()
    }

    @Test
    fun `resolveEventCustomType_otherType_matchesByCustomTypeName`() {
        val event = Event(
            id = 1,
            type = EventType.OTHER,
            customTypeName = "自定义事件",
            title = "x",
            time = 0L
        )
        val eventTypes = listOf(
            CustomType(id = 5, category = CustomCategory.EVENT_TYPE, name = "自定义事件", key = "")
        )
        val result = resolveEventCustomType(event, eventTypes)
        assertThat(result).isNotNull()
        assertThat(result?.id).isEqualTo(5L)
    }

    @Test
    fun `resolveEventCustomType_otherType_withNullCustomTypeName_returnsNull`() {
        val event = Event(id = 1, type = EventType.OTHER, customTypeName = null, title = "x", time = 0L)
        val eventTypes = listOf(
            CustomType(id = 5, category = CustomCategory.EVENT_TYPE, name = "任意", key = "")
        )
        val result = resolveEventCustomType(event, eventTypes)
        assertThat(result).isNull()
    }

    @Test
    fun `resolveEventCustomType_otherType_withUnknownCustomTypeName_returnsNull`() {
        val event = Event(
            id = 1,
            type = EventType.OTHER,
            customTypeName = "不存在",
            title = "x",
            time = 0L
        )
        val eventTypes = listOf(
            CustomType(id = 5, category = CustomCategory.EVENT_TYPE, name = "其他名字", key = "")
        )
        val result = resolveEventCustomType(event, eventTypes)
        assertThat(result).isNull()
    }

    // ─────────────────────────────────────────────────────────────
    // Gift.direction()
    // ─────────────────────────────────────────────────────────────

    @Test
    fun `Gift_direction_whenIsSentTrue_returnsSENT`() {
        val gift = Gift(id = 1, contactId = 1, giftName = "礼物", date = 0L, isSent = true)
        assertThat(gift.direction()).isEqualTo(GiftDirection.SENT)
    }

    @Test
    fun `Gift_direction_whenIsSentFalse_returnsRECEIVED`() {
        val gift = Gift(id = 2, contactId = 1, giftName = "礼物", date = 0L, isSent = false)
        assertThat(gift.direction()).isEqualTo(GiftDirection.RECEIVED)
    }

    // ─────────────────────────────────────────────────────────────
    // AnniversaryType.accentColor
    // ─────────────────────────────────────────────────────────────

    @Test
    fun `AnniversaryType_accentColor_forBirthday_returnsAnniversaryBirthday`() {
        assertThat(AnniversaryType.BIRTHDAY.accentColor).isEqualTo(AnniversaryBirthday)
    }

    @Test
    fun `AnniversaryType_accentColor_forAnniversary_returnsSignalPurple`() {
        assertThat(AnniversaryType.ANNIVERSARY.accentColor).isEqualTo(SignalPurple)
    }

    @Test
    fun `AnniversaryType_accentColor_forHoliday_returnsSignalAmber`() {
        assertThat(AnniversaryType.HOLIDAY.accentColor).isEqualTo(SignalAmber)
    }
}
