@file:OptIn(ExperimentalMaterial3Api::class)

package com.tang.prm.feature.divination.meihua

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.engine.divination.model.MeihuaData
import com.tang.prm.feature.divination.components.InfoRow
import com.tang.prm.feature.divination.components.InfoTag
import com.tang.prm.feature.divination.components.YaoDisplayData
import com.tang.prm.feature.divination.components.positionName
import com.tang.prm.ui.components.TerminalSectionHeader
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.SignalGreen
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

@Composable
internal fun InterpretationSection(data: MeihuaData) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val typography = LocalTypographyToken.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shapes.sm,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        border = BorderStroke(borders.hairline, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            TerminalSectionHeader(title = "卦辞")

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = data.mainHexagram.description,
                fontSize = Dimens.fontSizeSubtitle,
                lineHeight = 20.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (data.mainHexagram.guaciMeaning.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = data.mainHexagram.guaciMeaning,
                    fontFamily = FontFamily.Monospace,
                    fontSize = Dimens.fontSizeCaption,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 18.sp
                )
            }

            if (data.mainHexagram.hexagramMeaning.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "核心象义",
                    fontFamily = FontFamily.Monospace,
                    fontSize = Dimens.fontSizeCaption,
                    fontWeight = typography.weightBold,
                    color = SignalGreen
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = data.mainHexagram.hexagramMeaning,
                    fontFamily = FontFamily.Monospace,
                    fontSize = Dimens.fontSizeCaption,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 18.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "体用总断",
                fontFamily = FontFamily.Monospace,
                fontSize = Dimens.fontSizeCaption,
                fontWeight = typography.weightBold,
                color = SignalGreen
            )

            Spacer(modifier = Modifier.height(6.dp))

            val tiYongSummary = buildTiYongSummary(data)
            Text(
                text = tiYongSummary,
                fontSize = Dimens.fontSizeSubtitle,
                lineHeight = 20.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                thickness = 0.5.dp
            )
            Spacer(modifier = Modifier.height(8.dp))

            val deepAnalysis = buildDeepAnalysis(data)
            Text(
                text = deepAnalysis,
                fontSize = Dimens.fontSizeSubtitle,
                lineHeight = 20.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

internal fun buildMeihuaYaoDisplayData(data: MeihuaData): List<YaoDisplayData> {
    return data.yaosDetail.map { yao ->
        val trigramName = if (yao.position <= 3) data.mainHexagram.lower else data.mainHexagram.upper
        val element = if (yao.tiYong == "体") data.tiGua.element else data.yongGua.element

        val rightInfo = if (yao.tiYong == "体" || yao.tiYong == "用") {
            "${yao.tiYong} $trigramName·$element"
        } else {
            ""
        }

        YaoDisplayData(
            position = yao.position,
            isYang = yao.yaoType == "阳",
            isChanging = yao.isChanging,
            leftLabel = positionName(yao.position),
            rightInfo = rightInfo
        )
    }
}

internal fun buildTiYongSummary(data: MeihuaData): String {
    val lines = mutableListOf<String>()

    lines.add("体卦：${data.tiGua.name}（${data.tiGua.element}·${data.tiGua.nature}）${data.analysis.tiSeasonState}")
    lines.add("用卦：${data.yongGua.name}（${data.yongGua.element}·${data.yongGua.nature}）${data.analysis.yongSeasonState}")
    lines.add("体用关系：${data.analysis.tiYongRelation}")

    if (data.interName.isNotEmpty()) {
        lines.add("互卦：${data.interName} — 互下${data.analysis.inter1Relation}，互上${data.analysis.inter2Relation}")
    }

    if (data.changedName.isNotEmpty()) {
        lines.add("变卦：${data.changedName} — ${data.analysis.changedRelation}")
    }

    return lines.joinToString("\n")
}

internal fun buildDeepAnalysis(data: MeihuaData): String {
    val lines = mutableListOf<String>()

    lines.add("【体用旺衰】")
    lines.add("体卦${data.tiGua.element}于${data.analysis.season}${data.analysis.tiSeasonState}，用卦${data.yongGua.element}于${data.analysis.season}${data.analysis.yongSeasonState}。")

    lines.add("")
    lines.add("【生克链路】")
    lines.add("用→体：${data.analysis.tiYongRelation}")
    lines.add("互下→体：${data.analysis.inter1Relation}")
    lines.add("互上→体：${data.analysis.inter2Relation}")
    lines.add("变→体：${data.analysis.changedRelation}")

    lines.add("")
    lines.add("【动爻】")
    lines.add("${data.movingYao.yaoName}动，${data.movingYao.description}")

    if (data.changedHexagram != null) {
        lines.add("")
        lines.add("【变卦体用】")
        val changedTi = data.changedTiGua
        val changedYong = data.changedYongGua
        if (changedTi != null && changedYong != null) {
            lines.add("变体：${changedTi.name}（${changedTi.element}），变用：${changedYong.name}（${changedYong.element}）")
            lines.add("变卦体用关系：${data.analysis.changedTiYongRelation}")
        }
    }

    return lines.joinToString("\n")
}

@Composable
internal fun MeihuaHexagramInfoSection(data: MeihuaData) {
    val typography = LocalTypographyToken.current
    Text(
        text = data.originalName,
        fontSize = 28.sp, // Phase3-Custom: 28sp Hero 大字号
        fontWeight = FontWeight.ExtraLight, // Phase3-Custom: ExtraLight 字重少数派
        letterSpacing = 8.sp,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center
    )

    Spacer(modifier = Modifier.height(6.dp))

    Text(
        text = data.mainHexagram.description,
        fontSize = Dimens.fontSizeCaption,
        fontStyle = FontStyle.Italic,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center
    )

    Spacer(modifier = Modifier.height(16.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        InfoTag(
            text = data.calculation?.method ?: "起卦",
            color = SignalGreen
        )
        Spacer(modifier = Modifier.width(8.dp))
        InfoTag(
            text = "变 ${data.changedName}",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(8.dp))
        InfoTag(
            text = "互 ${data.interName}",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(8.dp))
        InfoTag(
            text = "${data.analysis.season}·${data.analysis.tiSeasonState}",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    Spacer(modifier = Modifier.height(16.dp))

    InfoRow(label = "起卦", value = data.calculation?.method ?: "—")
    InfoRow(label = "变卦", value = data.changedName)
    InfoRow(label = "互卦", value = data.interName)
    InfoRow(label = "动爻", value = data.movingYao.description)
    InfoRow(label = "干支", value = "${data.ganzhi.year} ${data.ganzhi.month} ${data.ganzhi.day} ${data.ganzhi.hour}")
    InfoRow(label = "时令", value = "${data.analysis.season} · 体${data.analysis.tiSeasonState} · 用${data.analysis.yongSeasonState}")
}
