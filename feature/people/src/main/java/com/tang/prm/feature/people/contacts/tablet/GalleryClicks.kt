package com.tang.prm.feature.people.contacts.tablet

/**
 * 平板详情页四栏内容区所需的回调集合。
 * 将 6 个 onClick 打包，避免 GalleryBody 参数列表过长。
 */
internal data class GalleryClicks(
    val onEventClick: (Long) -> Unit,
    val onAnniversaryClick: (Long) -> Unit,
    val onGiftClick: (Long) -> Unit,
    val onThoughtClick: (Long) -> Unit,
    val onConversationClick: (Long) -> Unit,
    val onPersonRelationClick: (Long) -> Unit = {}
)
