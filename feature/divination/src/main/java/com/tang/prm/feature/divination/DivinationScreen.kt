@file:OptIn(ExperimentalMaterial3Api::class)

package com.tang.prm.feature.divination

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.tang.prm.ui.navigation.DivinationHistoryRoute
import com.tang.prm.ui.navigation.MeihuaMethodRoute
import com.tang.prm.ui.navigation.LiuyaoCastRoute
import com.tang.prm.feature.divination.components.MethodCard
import com.tang.prm.feature.divination.components.StepIndicator
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalSpacingToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

@Composable
fun DivinationScreen(
    navController: NavController,
    viewModel: DivinationViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val spacing = LocalSpacingToken.current
    val typography = LocalTypographyToken.current

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        CenterAlignedTopAppBar(
            title = { StepIndicator(currentStep = 1, totalSteps = 3) },
            navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
                }
            },
            actions = {
                IconButton(onClick = { navController.navigate(DivinationHistoryRoute) }) {
                    Icon(
                        Icons.Default.History,
                        contentDescription = "历史记录",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
            },
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                containerColor = Color.Transparent
            )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = spacing.lg)
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "☯",
                    fontSize = 150.sp, // Phase3-Custom: 150sp Hero 大字号
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "选择占卜方式",
                fontSize = 20.sp, // Phase3-Custom: 20sp 标题非标准档位
                fontWeight = FontWeight.Light, // Phase3-Custom: Light 字重少数派
                letterSpacing = 4.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "每一种方法都有其独特的洞察视角",
                fontSize = Dimens.fontSizeSubtitle,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MethodCard(
                    modifier = Modifier.weight(1f),
                    icon = {
                        Text(
                            text = "梅",
                            fontSize = 32.sp, // Phase3-Custom: 32sp Hero 大字号
                            color = if (uiState.selectedMethod is DivinationMethod.Meihua) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    },
                    name = "梅花",
                    desc = "邵氏心易 · 四法起卦",
                    selected = uiState.selectedMethod is DivinationMethod.Meihua,
                    onClick = { viewModel.selectMethod(DivinationMethod.Meihua) },
                    verticalPadding = 24.dp
                )
                MethodCard(
                    modifier = Modifier.weight(1f),
                    icon = {
                        Text(
                            text = "☰",
                            fontSize = 32.sp, // Phase3-Custom: 32sp Hero 大字号
                            color = if (uiState.selectedMethod is DivinationMethod.Liuyao) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    },
                    name = "六爻",
                    desc = "京房八宫法 · 三钱起卦",
                    selected = uiState.selectedMethod is DivinationMethod.Liuyao,
                    onClick = { viewModel.selectMethod(DivinationMethod.Liuyao) },
                    verticalPadding = 24.dp
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            OutlinedButton(
                onClick = {
                    when (uiState.selectedMethod) {
                        is DivinationMethod.Meihua -> navController.navigate(MeihuaMethodRoute)
                        is DivinationMethod.Liuyao -> navController.navigate(LiuyaoCastRoute)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = shapes.button,
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = MaterialTheme.colorScheme.onSurface,
                    contentColor = MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(borders.thin, MaterialTheme.colorScheme.onSurface)
            ) {
                Text(
                    text = "下一步 →",
                    fontFamily = FontFamily.Monospace,
                    fontSize = Dimens.fontSizeBody,
                    fontWeight = typography.weightMedium
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
