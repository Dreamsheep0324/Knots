package com.tang.prm.feature.divination.meihua

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tang.prm.engine.divination.model.MeihuaData
import com.tang.prm.engine.divination.model.MeihuaYaoDetail
import com.tang.prm.feature.divination.components.TableCell
import com.tang.prm.feature.divination.components.TableHeaderCell
import com.tang.prm.feature.divination.components.positionName
import com.tang.prm.ui.theme.SignalAmber
import com.tang.prm.ui.theme.SignalCoral
import com.tang.prm.ui.theme.SignalGreen
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken

@Composable
internal fun YaoDetailTable(yaos: List<MeihuaYaoDetail>, data: MeihuaData) {
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
    val outline = MaterialTheme.colorScheme.outline
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shapes.sm,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(borders.thin, outline.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                TableHeaderCell("位", 1f)
                TableHeaderCell("型", 1f)
                TableHeaderCell("卦", 1f)
                TableHeaderCell("五行", 1f)
                TableHeaderCell("体用", 1f)
                TableHeaderCell("旺衰", 1f)
                TableHeaderCell("动", 0.6f)
            }

            yaos.forEachIndexed { index, yao ->
                val trigramName = if (yao.position <= 3) data.mainHexagram.lower else data.mainHexagram.upper
                val element = if (yao.tiYong == "体") data.tiGua.element else data.yongGua.element
                val seasonState = if (yao.tiYong == "体") data.analysis.tiSeasonState else data.analysis.yongSeasonState

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TableCell(positionName(yao.position), 1f, onSurface)
                    TableCell(yao.yaoType, 1f, onSurface)
                    TableCell(trigramName, 1f, onSurfaceVariant)
                    TableCell(element, 1f, onSurfaceVariant)
                    TableCell(yao.tiYong, 1f, if (yao.tiYong == "体") SignalGreen else SignalAmber)
                    TableCell(seasonState, 1f, onSurfaceVariant)
                    TableCell(if (yao.isChanging) "●" else "", 0.6f, if (yao.isChanging) SignalCoral else onSurfaceVariant)
                }

                if (index < yaos.size - 1) {
                    HorizontalDivider(
                        color = outline.copy(alpha = 0.2f),
                        thickness = 0.5.dp,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
            }
        }
    }
}
