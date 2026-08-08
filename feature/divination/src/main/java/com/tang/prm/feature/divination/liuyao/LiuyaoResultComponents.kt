@file:OptIn(ExperimentalMaterial3Api::class)

package com.tang.prm.feature.divination.liuyao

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
import com.tang.prm.engine.divination.model.LiuyaoData
import com.tang.prm.engine.divination.liuyao.LiuyaoEngine
import com.tang.prm.feature.divination.components.InfoRow
import com.tang.prm.feature.divination.components.InfoTag
import com.tang.prm.feature.divination.components.positionName
import com.tang.prm.ui.components.SectionHeader
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.SignalCoral
import com.tang.prm.ui.theme.SignalGreen
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

@Composable
internal fun TagsRow(liuyaoData: LiuyaoData) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        InfoTag(
            text = "${liuyaoData.palace.name}宫·${liuyaoData.palace.wuxing}",
            color = SignalGreen
        )
        Spacer(modifier = Modifier.width(8.dp))
        InfoTag(
            text = "变 ${liuyaoData.changedName}",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(8.dp))
        InfoTag(
            text = "互 ${liuyaoData.interName}",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (liuyaoData.voidBranches.isNotEmpty()) {
            Spacer(modifier = Modifier.width(8.dp))
            InfoTag(
                text = "空 ${liuyaoData.voidBranches.joinToString("")}",
                color = SignalCoral
            )
        }
    }
}

@Composable
internal fun InfoRows(liuyaoData: LiuyaoData) {
    Column(modifier = Modifier.fillMaxWidth()) {
        InfoRow(label = "宫位", value = "${liuyaoData.palace.name}宫·${liuyaoData.palace.wuxing}")
        InfoRow(label = "变卦", value = liuyaoData.changedName)
        InfoRow(label = "互卦", value = liuyaoData.interName)

        val changingDesc = if (liuyaoData.changingYaos.isEmpty()) {
            "静卦（无动爻）"
        } else {
            liuyaoData.changingYaos.joinToString("、") {
                "${positionName(it.position)}爻·${it.type}"
            }
        }
        InfoRow(label = "动爻", value = changingDesc)

        if (liuyaoData.voidBranches.isNotEmpty()) {
            InfoRow(label = "空亡", value = liuyaoData.voidBranches.joinToString("、"))
        }

        val ganzhi = liuyaoData.ganzhi
        InfoRow(
            label = "干支",
            value = "${ganzhi.year} ${ganzhi.month} ${ganzhi.day} ${ganzhi.hour}"
        )
    }
}

@Composable
internal fun InterpretationSection(liuyaoData: LiuyaoData) {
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
            SectionHeader(title = "卦辞")

            Spacer(modifier = Modifier.height(8.dp))

            val desc = getHexagramDescription(liuyaoData)
            if (desc.isNotEmpty()) {
                Text(
                    text = desc,
                    fontFamily = FontFamily.Monospace,
                    fontSize = Dimens.fontSizeSubtitle,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 20.sp
                )
            }

            val meaning = getHexagramGuaciMeaning(liuyaoData)
            if (meaning.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = meaning,
                    fontFamily = FontFamily.Monospace,
                    fontSize = Dimens.fontSizeCaption,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 18.sp
                )
            }

            val hexMeaning = getHexagramMeaning(liuyaoData)
            if (hexMeaning.isNotEmpty()) {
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
                    text = hexMeaning,
                    fontFamily = FontFamily.Monospace,
                    fontSize = Dimens.fontSizeCaption,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 18.sp
                )
            }

            if (liuyaoData.changingYaos.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "动爻提示：",
                    fontFamily = FontFamily.Monospace,
                    fontSize = Dimens.fontSizeCaption,
                    fontWeight = typography.weightBold,
                    color = SignalGreen
                )
                Spacer(modifier = Modifier.height(4.dp))
                liuyaoData.changingYaos.forEach { changingYao ->
                    Text(
                        text = "${positionName(changingYao.position)}爻·${changingYao.type}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = Dimens.fontSizeCaption,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                thickness = 0.5.dp
            )
            Spacer(modifier = Modifier.height(8.dp))

            liuyaoData.yaosDetail.forEach { detail ->
                val line = buildString {
                    append("${positionName(detail.position)}爻 ")
                    append("${detail.sixGod} ${detail.sixRelative} ${detail.najiaDizhi}${detail.wuxing}")
                    if (detail.isWorld) append(" [世]")
                    if (detail.isResponse) append(" [应]")
                    if (detail.isVoid) append(" [空]")
                    if (detail.isChanging) {
                        append(" → 变 ${detail.changedYao?.dizhi ?: ""}${detail.changedYao?.wuxing ?: ""}")
                        if (detail.changedYao?.isVoid == true) append(" [空]")
                    }
                }
                Text(
                    text = line,
                    fontFamily = FontFamily.Monospace,
                    fontSize = Dimens.fontSizeMicro,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 16.sp
                )
            }

            if (liuyaoData.specialPattern != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "特殊卦式：${liuyaoData.specialPattern}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = Dimens.fontSizeCaption,
                    fontWeight = typography.weightBold,
                    color = SignalGreen
                )
            }

            liuyaoData.specialAdvice?.let { advice ->
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = advice,
                    fontFamily = FontFamily.Monospace,
                    fontSize = Dimens.fontSizeCaption,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 18.sp
                )
            }

            if (liuyaoData.isChaotic) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = shapes.xs,
                    color = SignalCoral.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = "⚠ 乱动卦：${liuyaoData.chaoticReason ?: ""}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = Dimens.fontSizeMicro,
                        color = SignalCoral,
                        modifier = Modifier.padding(8.dp),
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

internal fun buildChangingNote(liuyaoData: LiuyaoData): String {
    if (liuyaoData.changingYaos.isEmpty()) return ""
    val yaoNames = liuyaoData.changingYaos.joinToString("·") { "${positionName(it.position)}爻" }
    return "$yaoNames 动 → ${liuyaoData.changedName}"
}

internal fun getHexagramDescription(liuyaoData: LiuyaoData): String {
    return LiuyaoEngine.getHexagramInfo(liuyaoData.originalName)?.description ?: ""
}

internal fun getHexagramGuaciMeaning(liuyaoData: LiuyaoData): String {
    return LiuyaoEngine.getHexagramInfo(liuyaoData.originalName)?.guaciMeaning ?: ""
}

internal fun getHexagramMeaning(liuyaoData: LiuyaoData): String {
    return LiuyaoEngine.getHexagramInfo(liuyaoData.originalName)?.hexagramMeaning ?: ""
}

@Composable
internal fun LiuyaoHexagramInfoSection(liuyaoData: LiuyaoData) {
    val typography = LocalTypographyToken.current
    Text(
        text = liuyaoData.originalName,
        fontSize = 28.sp, // Phase3-Custom: 28sp Hero 大字号
        fontWeight = FontWeight.ExtraLight, // Phase3-Custom: ExtraLight 字重少数派
        letterSpacing = 8.sp,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center
    )

    Spacer(modifier = Modifier.height(8.dp))

    val desc = getHexagramDescription(liuyaoData)
    if (desc.isNotEmpty()) {
        Text(
            text = desc,
            fontSize = Dimens.fontSizeCaption,
            fontStyle = FontStyle.Italic,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
    }

    Spacer(modifier = Modifier.height(16.dp))

    TagsRow(liuyaoData = liuyaoData)

    Spacer(modifier = Modifier.height(16.dp))

    InfoRows(liuyaoData = liuyaoData)
}
