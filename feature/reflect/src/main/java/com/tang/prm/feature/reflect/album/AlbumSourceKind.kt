package com.tang.prm.feature.reflect.album

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Image
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.tang.prm.domain.model.SourceTypes
import com.tang.prm.ui.theme.SignalAmber
import com.tang.prm.ui.theme.SignalGreen
import com.tang.prm.ui.theme.SignalPurple
import com.tang.prm.ui.theme.SignalSky

/**
 * 相册照片来源类型枚举。
 *
 * 收敛原先散落在 [PhotoAlbumViewModel.toggleFavorite] 与 [PhotoAlbumComponents.groupPhotosBySource]
 * 两处的 `sourceType → 中文标签` 映射，消除 fallback 文案分歧（"相册" vs "其他"）。
 * 同时替代 [PhotoEventView] 中用中文字符串做颜色判别的脆弱模式。
 *
 * 参照 favorites 子包 [com.tang.prm.feature.reflect.favorites.FavoriteType] 的范式：
 * 将 sourceType / label / color / icon 封装到单一枚举，所有调用方统一通过 [from] 工厂获取。
 */
internal enum class AlbumSourceKind(
    val sourceType: String,
    val label: String,
    val color: Color,
    val icon: ImageVector
) {
    EVENT(SourceTypes.ALBUM_EVENT, "事件", SignalGreen, Icons.Default.Event),
    CHAT(SourceTypes.ALBUM_CHAT, "对话", SignalSky, Icons.AutoMirrored.Filled.Chat),
    GIFT(SourceTypes.ALBUM_GIFT, "礼物", SignalAmber, Icons.Default.CardGiftcard),
    OTHER("", "其他", SignalPurple, Icons.Default.Image);

    companion object {
        /** 根据 sourceType 查找对应的 [AlbumSourceKind]，未匹配时返回 [OTHER]。 */
        fun from(sourceType: String?): AlbumSourceKind =
            sourceType?.let { src -> entries.find { it.sourceType == src } } ?: OTHER
    }
}
