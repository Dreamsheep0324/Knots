package com.tang.prm.feature.reflect.album

import androidx.compose.runtime.Immutable
import com.tang.prm.domain.model.AlbumPhoto

/**
 * 相册分组数据。被 [PhotoAlbumComponents]、[PhotoDayView]、[PhotoEventView] 跨文件引用，
 * 因此抽取到独立文件（原定义在 [PhotoAlbumScreen] 末尾）。
 *
 * [sourceKind] 用于结构化判别来源类型（替代中文字符串判别，见 AlbumSourceKind），
 * [subtitle] 仅为显示文本，不再承担判别职责。
 */
@Immutable
internal data class PhotoGroup(
    val groupType: String,
    val groupKey: String,
    val groupTitle: String,
    val subtitle: String?,
    val contactName: String?,
    val contactAvatar: String?,
    val contacts: List<Pair<String?, String?>>,
    val date: Long,
    val location: String?,
    val photos: List<AlbumPhoto>,
    val sourceKind: AlbumSourceKind = AlbumSourceKind.OTHER
)
