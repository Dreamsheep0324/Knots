package com.tang.prm.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.ui.graphics.vector.ImageVector
import com.tang.prm.domain.model.IntimacyTier

/**
 * 亲密度等级图标映射（Single Source of Truth）。
 *
 * 派生自 [IntimacyTier]，新增 tier 时只需在此扩展属性添加一行，
 * 所有 UI（手机 / 平板 / 卡片 / 详情）共享同一映射，避免散落两处 when 分支。
 */
val IntimacyTier.icon: ImageVector
    get() = when (this) {
        IntimacyTier.NEW -> Icons.Default.PersonAdd
        IntimacyTier.ACQUAINTANCE -> Icons.Default.PersonOutline
        IntimacyTier.FRIEND -> Icons.Default.People
        IntimacyTier.CLOSE -> Icons.Default.Favorite
        IntimacyTier.FAMILY -> Icons.Default.FavoriteBorder
    }
