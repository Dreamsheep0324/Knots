@file:Suppress("MatchingDeclarationName")

package com.tang.prm.feature.divination.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.feature.divination.components.positionName
import com.tang.prm.ui.components.TerminalSectionHeader
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.SignalGreen
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

/**
 * 动爻信息（具名 DTO）。
 * - [position] 爻位（1-6）
 * - [type] 动爻类型描述
 *
 * 替代原 `Triple<Int, Boolean, String>`：原 `Boolean`（isChanging）字段在渲染处被忽略，
 * 真正需要的是爻位 + 类型；具名类避免 `it.first` / `it.third` 这类位置取值歧义。
 */
internal data class ChangingYaoInfo(
    val position: Int,
    val type: String
)

@Composable
internal fun GuaciSection(
    description: String,
    guaciMeaning: String,
    hexagramMeaning: String,
    isMeihua: Boolean,
    changingYaos: List<ChangingYaoInfo>
) {
    if (description.isNotEmpty() || guaciMeaning.isNotEmpty() || hexagramMeaning.isNotEmpty()) {
        val shapes = LocalShapeToken.current
        val borders = LocalBorderToken.current
        val typography = LocalTypographyToken.current
        Spacer(modifier = Modifier.height(20.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = shapes.sm,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
            border = BorderStroke(borders.hairline, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                TerminalSectionHeader("卦辞")

                Spacer(modifier = Modifier.height(8.dp))

                if (description.isNotEmpty()) {
                    Text(
                        text = description,
                        fontSize = Dimens.fontSizeSubtitle,
                        lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                if (guaciMeaning.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = guaciMeaning,
                        fontFamily = FontFamily.Monospace,
                        fontSize = Dimens.fontSizeCaption,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp
                    )
                }

                if (hexagramMeaning.isNotEmpty()) {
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
                        text = hexagramMeaning,
                        fontFamily = FontFamily.Monospace,
                        fontSize = Dimens.fontSizeCaption,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp
                    )
                }

                if (!isMeihua && changingYaos.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "动爻提示",
                        fontFamily = FontFamily.Monospace,
                        fontSize = Dimens.fontSizeCaption,
                        fontWeight = typography.weightBold,
                        color = SignalGreen
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    changingYaos.forEach { yao ->
                        Text(
                            text = "${positionName(yao.position)}爻·${yao.type}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = Dimens.fontSizeCaption,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }
}
