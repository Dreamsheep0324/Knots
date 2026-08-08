package com.tang.prm.feature.reflect.thoughts

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.domain.usecase.GamificationState
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken
import com.tang.prm.ui.components.AppCard
import com.tang.prm.ui.theme.SignalAmber

@Composable
internal fun ThoughtLevelBanner(gamification: GamificationState?) {
    val motion = LocalMotionToken.current
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // gamification 未加载时显示 loading 占位，不显示伪数据
        if (gamification == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.material3.CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = SignalAmber
                )
            }
            return@AppCard
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = SignalAmber.copy(alpha = motion.alphaFaint),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.Star,
                        contentDescription = null,
                        tint = SignalAmber,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            LevelProgressBar(gamification = gamification)

            Spacer(modifier = Modifier.width(10.dp))

            LevelStatsRow(streak = gamification.streak)
        }
    }
}

@Composable
private fun RowScope.LevelProgressBar(gamification: GamificationState) {
    val typography = LocalTypographyToken.current
    val motion = LocalMotionToken.current
    Column(modifier = Modifier.weight(1f)) {
        Text(
            "Lv.${gamification.currentLevel}",
            fontFamily = FontFamily.Monospace,
            fontSize = 13.sp, // Phase3-Custom: 13sp 非标准字号档位
            fontWeight = typography.weightSemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            "EXP ${gamification.currentExp}/${gamification.expForNextLevel}" +
                " · 距离 Lv.${gamification.nextLevel} 还需 ${gamification.expToNextLevel} EXP",
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp, // Phase3-Custom: 硬编码字号（= typography.label 档位值，语义未收编）
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 2.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LinearProgressIndicator(
                progress = { gamification.levelProgress },
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)), // Phase3-Custom: 2dp 进度条小圆角
                color = SignalAmber,
                trackColor = SignalAmber.copy(alpha = motion.alphaFaint),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                "${(gamification.levelProgress * 100).toInt()}%",
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp, // Phase3-Custom: 9sp 非标准字号档位
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun LevelStatsRow(streak: Int) {
    val typography = LocalTypographyToken.current
    val motion = LocalMotionToken.current
    Surface(
        shape = RoundedCornerShape(10.dp), // Phase3-Custom: 10dp 等级徽章圆角
        color = SignalAmber.copy(alpha = motion.alphaFaint)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "$streak",
                fontFamily = FontFamily.Monospace,
                fontSize = 18.sp, // Phase3-Custom: 18sp 等级大字号
                fontWeight = typography.weightBold,
                color = SignalAmber
            )
            Text(
                "STREAK",
                fontFamily = FontFamily.Monospace,
                fontSize = 8.sp, // Phase3-Custom: 8sp 非标准字号档位
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 0.5.sp
            )
        }
    }
}
