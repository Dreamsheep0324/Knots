package com.tang.prm.ui.theme.skins

import com.tang.prm.ui.theme.ClassicDesignToken
import com.tang.prm.ui.theme.DesignToken

/**
 * Gallery 皮肤：占位实现，阶段 4 填充真实色板。
 *
 * 当前委托 [ClassicDesignToken]，确保编译通过 + 切换到 Gallery 无视觉差异。
 *
 * TODO(阶段4): 设计 Gallery 7 维度 Token
 * - 颜色：暖米墨绿
 * - 形状：更小圆角（2-6dp）
 * - 字体：FontFamily.Serif（注意 TypographyToken 当前无 fontFamily 字段，
 *   若 Gallery 需差异化字族，需先恢复该字段并接入 toMaterialTypography）
 * - 动效：更慢 + Linear 缓动
 * - elevation：更扁平
 * - border：更细
 * - spacing：更紧凑
 */
val GalleryDesignToken: DesignToken = ClassicDesignToken
