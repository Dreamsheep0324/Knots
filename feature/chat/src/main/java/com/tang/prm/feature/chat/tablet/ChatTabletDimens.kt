package com.tang.prm.feature.chat.tablet

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 平板对话界面布局常量 — 集中管理避免硬编码（#28）。
 *
 * 三栏布局：左对话列表 + 中央剧本舞台 + 右角色信息
 */
internal object ChatTabletDimens {
    /** 左栏（对话列表）宽度 */
    val LeftPaneWidth = 380.dp

    /** 右栏（角色信息）宽度 */
    val RightPaneWidth = 400.dp

    /** 栏内边距 */
    val PanePadding = 28.dp

    /** 中央舞台内边距 */
    val StagePadding = 40.dp

    /** 列表底部预留高度 */
    val ListBottomSpacing = 40.dp

    /** 标题字号 */
    val TitleFontSize = 28.sp

    /** 副标题字号 */
    val SubtitleFontSize = 13.sp

    /** 搜索栏圆角 */
    val SearchBarCornerRadius = 12.dp

    /** 列表项圆角 */
    val ListItemCornerRadius = 10.dp

    /** 气泡圆角半径 */
    val BubbleCornerRadius = 14.dp

    /** 气泡图片固定高度（平板剧本风格） */
    val BubbleImageHeight = 180.dp

    /** 气泡内容字号 */
    val BubbleContentFontSize = 15.sp

    /** 操作按钮尺寸 */
    val ActionButtonSize = 40.dp

    /** 操作按钮图标尺寸 */
    val ActionButtonIconSize = 18.dp

    /** 头像尺寸 */
    val AvatarSize = 44.dp

    /** 小头像尺寸（气泡内） */
    val BubbleAvatarSize = 36.dp
}
