@file:Suppress("MatchingDeclarationName")

package com.tang.prm.ui.theme

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 应用统一尺寸常量。
 *
 * 命名约定：
 * - `padding*` / `spacing*`：内边距与间距
 * - `corner*`：圆角半径（与 [TangShapes] 对应）
 * - `icon*` / `avatar*`：图标与头像尺寸
 * - `elevation*`：阴影高度
 * - `*Weight`：布局权重
 *
 * 散落在各 Composable 中的魔法 dp/sp 值应优先使用本对象中的常量。
 */
object Dimens {
    // ── 内边距 ──────────────────────────────────────────────
    val paddingPage = 16.dp
    val paddingCard = 16.dp
    val paddingXxl = 32.dp
    /** 设置列表项垂直内边距（SettingsEntryItem/ThemeEntryItem 等共用） */
    val paddingEntryVertical = 14.dp

    // ── 间距 ────────────────────────────────────────────────
    val spacingLg = 16.dp
    val spacingXxl = 24.dp
    /** 设置列表项图标与文字之间的间距 */
    val spacingEntryGap = 14.dp

    // ── 圆角半径（与 TangShapes 对应） ─────────────────────
    val cornerXs = 4.dp
    val cornerSmall = 8.dp
    val cornerMedium = 12.dp
    val cornerLarge = 16.dp
    val cornerXl = 20.dp
    val cornerXxl = 24.dp

    // ── 图标尺寸 ───────────────────────────────────────────
    val iconSmall = 16.dp
    val iconXxl = 64.dp
    /** 徽章背景圆形尺寸（FormSectionLabel 等图标圆背景） */
    val iconBadgeBg = 28.dp
    /** 徽章内图标尺寸（配 iconBadgeBg 使用） */
    val iconBadge = 14.dp
    /** 设置项图标背景尺寸（SettingsEntryItem/ThemeEntryItem 等共用） */
    val iconEntryBg = 40.dp
    /** 设置项内图标尺寸（配 iconEntryBg 使用） */
    val iconEntry = 22.dp

    // ── 字体大小 ───────────────────────────────────────────
    /** 微标签字号（标签、指示器、表头小字） */
    val fontSizeMicro = 10.sp
    /** 说明文字字号（小标签、元信息、卡片副标题） */
    val fontSizeCaption = 11.sp
    /** 设置项副标题字号（SettingsEntryItem 等共用） */
    val fontSizeSubtitle = 12.sp
    /** 正文字号 */
    val fontSizeBody = 14.sp
    /** 标题字号（屏幕/区块标题） */
    val fontSizeTitle = 16.sp

    // ── 头像尺寸 ───────────────────────────────────────────
    val avatarMedium = 48.dp

    // ── 阴影 ───────────────────────────────────────────────
    val elevationCard = 3.dp

    // ── 平板布局 ───────────────────────────────────────────
    val railWidth = 205.dp
    /** 平板模式下反思模块三界面（足迹/想法/收藏）以及相册界面的左右内边距 */
    val tabletContentHorizontalPadding = 48.dp
}
