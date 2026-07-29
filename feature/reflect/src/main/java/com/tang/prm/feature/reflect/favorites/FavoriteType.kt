package com.tang.prm.feature.reflect.favorites

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import com.tang.prm.domain.model.SourceTypes
import com.tang.prm.ui.navigation.EventDetailRoute
import com.tang.prm.ui.navigation.ChatDetailRoute
import com.tang.prm.ui.navigation.ThoughtsRoute
import com.tang.prm.ui.navigation.GiftDetailRoute
import com.tang.prm.ui.navigation.PhotoAlbumRoute

// 18 个 isSystemInDarkTheme() 二选一颜色属性已迁移到 TermPalette.kt
// 通过 LocalTermColors CompositionLocal 提供主题感知的终端风格调色板

internal enum class FavoriteType(
    val code: String,
    val label: String,
    val filterLabel: String,
    val source: String,
    val shortCode: String
) {
    EVENT(SourceTypes.EVENT, "事件", "事件", "事件记录", "事件"),
    DIALOG(SourceTypes.DIALOG, "对话", "对话", "聊天记录", "对话"),
    THOUGHT(SourceTypes.THOUGHT, "想法", "想法", "想法本", "想法"),
    GIFT(SourceTypes.GIFT, "礼物", "礼物", "礼物记录", "礼物"),
    PHOTO(SourceTypes.PHOTO, "图片", "图片", "相册", "图片");

    val borderColor: Color
        @Composable @ReadOnlyComposable get() = when (this) {
            EVENT -> FavoriteTypeBorderColorEvent
            DIALOG -> FavoriteTypeBorderColorDialog
            THOUGHT -> FavoriteTypeBorderColorThought
            GIFT -> FavoriteTypeBorderColorGift
            PHOTO -> FavoriteTypeBorderColorPhoto
        }

    companion object {
        fun fromCode(code: String): FavoriteType = entries.find { it.code == code } ?: EVENT
    }
}

/**
 * 相对时间文案。注入 [now] 参数以便测试注入固定时间，避免读系统时钟。
 *
 * 6 个分支边界：刚刚 / X分钟前 / X小时前 / X天前 / X月前 / X年前。
 */
internal fun getRelativeTime(timestamp: Long, now: Long = System.currentTimeMillis()): String {
    val diff = now - timestamp
    val minutes = diff / MINUTE_MS
    val hours = diff / HOUR_MS
    val days = diff / DAY_MS
    return when {
        minutes < 1 -> "刚刚"
        minutes < MINUTES_PER_HOUR -> "${minutes}分钟前"
        hours < HOURS_PER_DAY -> "${hours}小时前"
        days < DAYS_PER_MONTH -> "${days}天前"
        days < DAYS_PER_YEAR -> "${days / DAYS_PER_MONTH}月前"
        else -> "${days / DAYS_PER_YEAR}年前"
    }
}

private const val MINUTE_MS = 60L * 1000L
private const val HOUR_MS = 60L * 60L * 1000L
private const val DAY_MS = 24L * 60L * 60L * 1000L
private const val MINUTES_PER_HOUR = 60L
private const val HOURS_PER_DAY = 24L
private const val DAYS_PER_MONTH = 30L
private const val DAYS_PER_YEAR = 365L

internal fun getRouteForType(sourceType: String, sourceId: Long): Any? {
    return when (sourceType) {
        SourceTypes.EVENT -> EventDetailRoute(sourceId)
        SourceTypes.DIALOG -> ChatDetailRoute(sourceId)
        SourceTypes.THOUGHT -> ThoughtsRoute
        SourceTypes.GIFT -> GiftDetailRoute(sourceId)
        SourceTypes.PHOTO -> PhotoAlbumRoute.targeting(sourceId)
        else -> null
    }
}
