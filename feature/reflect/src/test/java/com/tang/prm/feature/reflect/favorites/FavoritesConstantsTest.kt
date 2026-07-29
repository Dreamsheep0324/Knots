package com.tang.prm.feature.reflect.favorites

import com.google.common.truth.Truth.assertThat
import com.tang.prm.domain.model.SourceTypes
import com.tang.prm.ui.navigation.ChatDetailRoute
import com.tang.prm.ui.navigation.EventDetailRoute
import com.tang.prm.ui.navigation.GiftDetailRoute
import com.tang.prm.ui.navigation.PhotoAlbumRoute
import com.tang.prm.ui.navigation.ThoughtsRoute
import org.junit.jupiter.api.Test

/**
 * [FavoritesConstants] 纯函数单元测试。
 *
 * 覆盖 [getRelativeTime] 6 个分支边界与 [getRouteForType] 5 个分支 + fallback。
 */
class FavoritesConstantsTest {

    // 固定基准时间：2026-07-28 12:00:00 UTC
    private val now = 1754299200000L

    @Test
    fun getRelativeTime_刚刚_不足1分钟() {
        val timestamp = now - 30_000L // 30 秒前
        assertThat(getRelativeTime(timestamp, now)).isEqualTo("刚刚")
    }

    @Test
    fun getRelativeTime_刚刚_刚好0分钟边界() {
        val timestamp = now - 59_999L // 不足 1 分钟
        assertThat(getRelativeTime(timestamp, now)).isEqualTo("刚刚")
    }

    @Test
    fun getRelativeTime_分钟前_1分钟() {
        val timestamp = now - 60_000L
        assertThat(getRelativeTime(timestamp, now)).isEqualTo("1分钟前")
    }

    @Test
    fun getRelativeTime_分钟前_59分钟() {
        val timestamp = now - 59 * 60_000L
        assertThat(getRelativeTime(timestamp, now)).isEqualTo("59分钟前")
    }

    @Test
    fun getRelativeTime_小时前_1小时() {
        val timestamp = now - 60 * 60_000L
        assertThat(getRelativeTime(timestamp, now)).isEqualTo("1小时前")
    }

    @Test
    fun getRelativeTime_小时前_23小时() {
        val timestamp = now - 23 * 60 * 60_000L
        assertThat(getRelativeTime(timestamp, now)).isEqualTo("23小时前")
    }

    @Test
    fun getRelativeTime_天前_1天() {
        val timestamp = now - 24 * 60 * 60_000L
        assertThat(getRelativeTime(timestamp, now)).isEqualTo("1天前")
    }

    @Test
    fun getRelativeTime_天前_29天() {
        val timestamp = now - 29 * 24 * 60 * 60_000L
        assertThat(getRelativeTime(timestamp, now)).isEqualTo("29天前")
    }

    @Test
    fun getRelativeTime_月前_30天() {
        val timestamp = now - 30 * 24 * 60 * 60_000L
        assertThat(getRelativeTime(timestamp, now)).isEqualTo("1月前")
    }

    @Test
    fun getRelativeTime_月前_364天() {
        val timestamp = now - 364 * 24 * 60 * 60_000L
        assertThat(getRelativeTime(timestamp, now)).isEqualTo("${364 / 30}月前")
    }

    @Test
    fun getRelativeTime_年前_365天() {
        val timestamp = now - 365 * 24 * 60 * 60_000L
        assertThat(getRelativeTime(timestamp, now)).isEqualTo("1年前")
    }

    @Test
    fun getRelativeTime_年前_多年() {
        val timestamp = now - 3 * 365 * 24 * 60 * 60_000L
        assertThat(getRelativeTime(timestamp, now)).isEqualTo("3年前")
    }

    @Test
    fun getRelativeTime_默认now_读系统时钟() {
        // 不传 now 参数，应使用 System.currentTimeMillis()，结果应是 6 个分支之一
        val result = getRelativeTime(System.currentTimeMillis() - 30_000L)
        assertThat(result).isEqualTo("刚刚")
    }

    @Test
    fun getRouteForType_event_返回EventDetailRoute() {
        val route = getRouteForType(SourceTypes.EVENT, 100L)
        assertThat(route).isInstanceOf(EventDetailRoute::class.java)
        assertThat((route as EventDetailRoute).eventId).isEqualTo(100L)
    }

    @Test
    fun getRouteForType_dialog_返回ChatDetailRoute() {
        val route = getRouteForType(SourceTypes.DIALOG, 200L)
        assertThat(route).isInstanceOf(ChatDetailRoute::class.java)
    }

    @Test
    fun getRouteForType_thought_返回ThoughtsRoute() {
        val route = getRouteForType(SourceTypes.THOUGHT, 300L)
        assertThat(route).isInstanceOf(ThoughtsRoute::class.java)
    }

    @Test
    fun getRouteForType_gift_返回GiftDetailRoute() {
        val route = getRouteForType(SourceTypes.GIFT, 400L)
        assertThat(route).isInstanceOf(GiftDetailRoute::class.java)
    }

    @Test
    fun getRouteForType_photo_返回PhotoAlbumRoute() {
        val route = getRouteForType(SourceTypes.PHOTO, 500L)
        assertThat(route).isInstanceOf(PhotoAlbumRoute::class.java)
        assertThat((route as PhotoAlbumRoute).photoId).isEqualTo(500L)
    }

    @Test
    fun getRouteForType_未知类型_返回null() {
        val route = getRouteForType("UNKNOWN_TYPE", 600L)
        assertThat(route).isNull()
    }

    @Test
    fun favoriteType_fromCode_已知code_返回对应枚举() {
        assertThat(FavoriteType.fromCode(SourceTypes.EVENT)).isEqualTo(FavoriteType.EVENT)
        assertThat(FavoriteType.fromCode(SourceTypes.DIALOG)).isEqualTo(FavoriteType.DIALOG)
        assertThat(FavoriteType.fromCode(SourceTypes.THOUGHT)).isEqualTo(FavoriteType.THOUGHT)
        assertThat(FavoriteType.fromCode(SourceTypes.GIFT)).isEqualTo(FavoriteType.GIFT)
        assertThat(FavoriteType.fromCode(SourceTypes.PHOTO)).isEqualTo(FavoriteType.PHOTO)
    }

    @Test
    fun favoriteType_fromCode_未知code_默认返回EVENT() {
        assertThat(FavoriteType.fromCode("NON_EXISTENT")).isEqualTo(FavoriteType.EVENT)
    }
}
