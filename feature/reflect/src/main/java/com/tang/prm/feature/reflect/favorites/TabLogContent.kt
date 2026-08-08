package com.tang.prm.feature.reflect.favorites

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.domain.model.Favorite
import com.tang.prm.ui.theme.SignalGreen
import com.tang.prm.ui.animation.primitives.rememberBreathingPulse
import com.tang.prm.domain.util.DateUtils
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

@Composable
internal fun TabLogContent(favorites: List<Favorite>) {
    LogHeader(favorites = favorites)

    val groupedByDate = remember(favorites) {
        favorites
            .sortedByDescending { it.createdAt }
            .groupBy { DateUtils.formatDate(it.createdAt) }
            .mapValues { entry ->
                // 简化 Triple→Pair，移除始终为 "ADD" 的死字段
                entry.value.map { fav ->
                    Pair(DateUtils.formatTime(fav.createdAt), fav)
                }
            }
    }

    groupedByDate.forEach { (date, entries) ->
        LogDateHeader(date = date)
        entries.forEach { (time, fav) ->
            LogEntry(time = time, fav = fav)
        }
    }

    LogFooter(totalCount = favorites.size, dateCount = groupedByDate.size)
}

@Composable
private fun LogHeader(favorites: List<Favorite>) {
    val typography = LocalTypographyToken.current
    TermPathBar(segments = listOf("~", "var", "log", "favorites.log"))
    TermCommentLine("# 实时收藏操作日志")
    TermPromptLine("tail -f /var/log/favorites.log")
    TermThickSeparator()

    val pulseAlpha by rememberBreathingPulse(minAlpha = 0.3f, maxAlpha = 1f, cycleDuration = 3000)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(SignalGreen.copy(alpha = pulseAlpha))
        )
        // 只显示真实的 ADD 计数
        Text("ADD: ", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = TermText) // Phase3-Custom: 11sp 非标准字号档位
        Text(
            "${favorites.size}",
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp, // Phase3-Custom: 11sp 非标准字号档位
            fontWeight = typography.weightBold,
            color = TermText
        )
    }

    TermSeparator()
}

@Composable
private fun LogDateHeader(date: String) {
    Text(
        "── $date ──",
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
        fontFamily = FontFamily.Monospace,
        fontSize = 10.sp, // Phase3-Custom: 硬编码字号（= typography.label 档位值，语义未收编）
        color = TermComment,
        letterSpacing = 1.sp
    )
}

@Composable
private fun LogEntry(time: String, fav: Favorite) {
    val type = FavoriteType.fromCode(fav.sourceType)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 2.dp)
    ) {
        LogEntryMainRow(time = time, fav = fav, type = type)
        LogEntrySubRow(type = type, description = fav.description)
    }
}

@Composable
private fun LogEntryMainRow(time: String, fav: Favorite, type: FavoriteType) {
    val typography = LocalTypographyToken.current
    val borders = LocalBorderToken.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            time,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp, // Phase3-Custom: 硬编码字号（= typography.label 档位值，语义未收编）
            color = TermComment,
            modifier = Modifier.width(32.dp)
        )
        // op 始终为 "ADD"，直接写死
        Text(
            "ADD",
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp, // Phase3-Custom: 硬编码字号（= typography.label 档位值，语义未收编）
            fontWeight = typography.weightBold,
            color = SignalGreen
        )
        Spacer(modifier = Modifier.width(4.dp))
        Box(
            modifier = Modifier
                .border(borders.thin, TermMuted, RoundedCornerShape(1.dp)) // Phase3-Custom: 1dp 终端徽章小圆角
                .padding(horizontal = 3.dp, vertical = 0.dp)
        ) {
            Text(
                type.shortCode,
                fontFamily = FontFamily.Monospace,
                fontSize = 8.sp, // Phase3-Custom: 8sp 非标准字号档位
                color = TermMuted,
                letterSpacing = 0.5.sp
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            fav.title,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp, // Phase3-Custom: 硬编码字号（= typography.label 档位值，语义未收编）
            color = TermHighlight,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            "#${fav.sourceId}",
            fontFamily = FontFamily.Monospace,
            fontSize = 8.sp, // Phase3-Custom: 8sp 非标准字号档位
            color = TermDim
        )
    }
}

@Composable
private fun LogEntrySubRow(type: FavoriteType, description: String?) {
    Row(modifier = Modifier.padding(start = 32.dp)) {
        Text(
            "↳ 来自「${type.source}」",
            fontFamily = FontFamily.Monospace,
            fontSize = 9.sp, // Phase3-Custom: 9sp 非标准字号档位
            color = TermComment
        )
        description?.let { desc ->
            Text(
                " · $desc",
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp, // Phase3-Custom: 9sp 非标准字号档位
                color = TermComment,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun LogFooter(totalCount: Int, dateCount: Int) {
    Text(
        "-- 共 $totalCount 条记录 · $dateCount 个日期 --",
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        fontFamily = FontFamily.Monospace,
        fontSize = 10.sp, // Phase3-Custom: 硬编码字号（= typography.label 档位值，语义未收编）
        color = TermComment
    )
}
