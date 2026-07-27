package com.tang.prm.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tang.prm.feature.home.tablet.JournalDateBanner
import com.tang.prm.feature.home.tablet.JournalDecorCard
import com.tang.prm.feature.home.tablet.JournalPhotoCard
import com.tang.prm.feature.home.tablet.JournalQuickAccess
import com.tang.prm.feature.home.tablet.JournalRelationshipOverview
import com.tang.prm.feature.home.tablet.JournalStatsOverview
import com.tang.prm.feature.home.tablet.JournalTimelineCard
import com.tang.prm.ui.animation.primitives.staggeredAppear

// ── 日记风格平板首页 ──────────────────────────────────────────────

/**
 * 平板模式首页入口：日记风格三段式布局。
 *
 * 1. 日期横幅（[JournalDateBanner]）
 * 2. 中间区域：时间线（[JournalTimelineCard]）+ 关系概览（[JournalRelationshipOverview]）+ 装饰卡片（[JournalDecorCard]）
 * 3. 底部区域：快捷入口（[JournalQuickAccess]）+ 数据一览（[JournalStatsOverview]）+ 拍立得（[JournalPhotoCard]）
 *
 * 子组件已拆分至 [com.tang.prm.feature.home.tablet] 子包，每个组件一个文件。
 * 入口仅负责组合与 staggeredAppear 入场动画的触发键。
 */
@Composable
internal fun JournalTabletHome(
    uiState: HomeUiState,
    channels: List<ChannelDef>,
    onChannelClick: (Any) -> Unit,
    onDecorPhotoPathChange: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    // 每次进入界面生成新的触发键，让 staggeredAppear 重新播放
    val appearKey = remember { Any() }
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. 日期横幅
        JournalDateBanner(
            greeting = uiState.data.greeting,
            pendingTodoCount = uiState.data.pendingTodos.size,
            upcomingAnniversaryCount = uiState.data.upcomingAnniversaries.size,
            modifier = Modifier.staggeredAppear(index = 0, triggerKey = appearKey)
        )

        // 2. 中间区域：时间线 + 右栏（关系概览 + 装饰卡片）
        Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min).staggeredAppear(index = 1, triggerKey = appearKey),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            JournalTimelineCard(
                recentEvents = uiState.data.recentEvents,
                upcomingAnniversaries = uiState.data.upcomingAnniversaries,
                modifier = Modifier.weight(0.5f).fillMaxHeight()
            )
            Column(
                modifier = Modifier.weight(0.5f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                JournalRelationshipOverview(
                    tierDistribution = uiState.data.stats.tierDistribution,
                    totalContactCount = uiState.data.stats.contactCount
                )
                JournalDecorCard(modifier = Modifier.fillMaxWidth().height(120.dp))
            }
        }

        // 3. 底部区域：快捷入口 + 数据一览 + 装饰组件（三列对齐，填满剩余高度）
        Row(
            modifier = Modifier.fillMaxWidth().weight(1f).staggeredAppear(index = 2, triggerKey = appearKey),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            JournalQuickAccess(
                channels = channels,
                onChannelClick = onChannelClick,
                modifier = Modifier.weight(0.33f).fillMaxHeight()
            )
            JournalStatsOverview(
                stats = uiState.data.stats,
                modifier = Modifier.weight(0.34f).fillMaxHeight()
            )
            JournalPhotoCard(
                photoPath = uiState.data.decorPhotoPath,
                onPhotoPathChange = onDecorPhotoPathChange,
                modifier = Modifier.weight(0.33f).fillMaxHeight()
            )
        }
    }
}
