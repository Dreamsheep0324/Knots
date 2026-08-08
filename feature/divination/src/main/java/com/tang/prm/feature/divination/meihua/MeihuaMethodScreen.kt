@file:OptIn(ExperimentalMaterial3Api::class)

package com.tang.prm.feature.divination.meihua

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
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Visibility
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.tang.prm.feature.divination.DivinationViewModel
import com.tang.prm.feature.divination.MeihuaMethodType
import com.tang.prm.feature.divination.components.MethodCard
import com.tang.prm.feature.divination.components.StepIndicator
import com.tang.prm.ui.navigation.DivinationRoute
import com.tang.prm.ui.navigation.ExternalOmenRoute
import com.tang.prm.ui.navigation.MeihuaResultRoute
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalSpacingToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

@Composable
fun MeihuaMethodScreen(
    navController: NavController,
    viewModel: DivinationViewModel = hiltViewModel(
        viewModelStoreOwner = navController.getBackStackEntry(DivinationRoute)
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showNumberDialog by remember { mutableStateOf(false) }
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val spacing = LocalSpacingToken.current
    val typography = LocalTypographyToken.current

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        CenterAlignedTopAppBar(
            title = { StepIndicator(currentStep = 2, totalSteps = 3) },
            navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "返回",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
            },
            actions = {
                Spacer(modifier = Modifier.width(48.dp))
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
                    fontSize = 130.sp, // Phase3-Custom: 130sp Hero 大字号
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "选择起卦方式",
                fontSize = 20.sp, // Phase3-Custom: 20sp 标题非标准档位
                fontWeight = FontWeight.Light, // Phase3-Custom: Light 字重少数派
                letterSpacing = 4.sp,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "邵氏心易 · 四法起卦",
                fontSize = Dimens.fontSizeSubtitle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MethodCard(
                    modifier = Modifier.weight(1f),
                    icon = {
                        MethodCardIcon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = "时间",
                            selected = uiState.selectedMeihuaMethod is MeihuaMethodType.Time
                        )
                    },
                    name = "时间",
                    desc = "年月日时",
                    selected = uiState.selectedMeihuaMethod is MeihuaMethodType.Time,
                    onClick = { viewModel.selectMeihuaMethod(MeihuaMethodType.Time) }
                )
                MethodCard(
                    modifier = Modifier.weight(1f),
                    icon = {
                        MethodCardIcon(
                            imageVector = Icons.Default.Pin,
                            contentDescription = "数字",
                            selected = uiState.selectedMeihuaMethod is MeihuaMethodType.Number
                        )
                    },
                    name = "数字",
                    desc = "输入两组数",
                    selected = uiState.selectedMeihuaMethod is MeihuaMethodType.Number,
                    onClick = { viewModel.selectMeihuaMethod(MeihuaMethodType.Number) }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MethodCard(
                    modifier = Modifier.weight(1f),
                    icon = {
                        MethodCardIcon(
                            imageVector = Icons.Default.Shuffle,
                            contentDescription = "随机",
                            selected = uiState.selectedMeihuaMethod is MeihuaMethodType.Random
                        )
                    },
                    name = "随机",
                    desc = "随机起卦",
                    selected = uiState.selectedMeihuaMethod is MeihuaMethodType.Random,
                    onClick = { viewModel.selectMeihuaMethod(MeihuaMethodType.Random) }
                )
                MethodCard(
                    modifier = Modifier.weight(1f),
                    icon = {
                        MethodCardIcon(
                            imageVector = Icons.Default.Visibility,
                            contentDescription = "外应",
                            selected = uiState.selectedMeihuaMethod is MeihuaMethodType.External
                        )
                    },
                    name = "外应",
                    desc = "观象取卦",
                    selected = uiState.selectedMeihuaMethod is MeihuaMethodType.External,
                    onClick = { viewModel.selectMeihuaMethod(MeihuaMethodType.External) }
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            OutlinedButton(
                onClick = {
                    when (uiState.selectedMeihuaMethod) {
                        is MeihuaMethodType.External -> {
                            navController.navigate(ExternalOmenRoute)
                        }
                        is MeihuaMethodType.Number -> {
                            if (uiState.meihuaInput.numberInput.isEmpty() || uiState.meihuaInput.numberInputB.isEmpty()) {
                                showNumberDialog = true
                            } else {
                                viewModel.generateMeihuaResult()
                                if (viewModel.uiState.value.dialog.inputError.isNotEmpty()) {
                                    showNumberDialog = true
                                } else {
                                    navController.navigate(MeihuaResultRoute)
                                }
                            }
                        }
                        else -> {
                            viewModel.generateMeihuaResult()
                            navController.navigate(MeihuaResultRoute)
                        }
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

    if (showNumberDialog) {
        NumberInputDialog(
            currentValueA = uiState.meihuaInput.numberInput,
            currentValueB = uiState.meihuaInput.numberInputB,
            onValueChangeA = { viewModel.updateNumberInput(it) },
            onValueChangeB = { viewModel.updateNumberInputB(it) },
            onDismiss = { showNumberDialog = false },
            onConfirm = {
                showNumberDialog = false
                viewModel.generateMeihuaResult()
                navController.navigate(MeihuaResultRoute)
            }
        )
    }
}

/** 起卦方式卡片的图标。selected 决定 tint，与 MethodCard 边框配色保持一致。 */
@Composable
private fun MethodCardIcon(
    imageVector: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    selected: Boolean
) {
    Icon(
        imageVector = imageVector,
        contentDescription = contentDescription,
        modifier = Modifier.size(28.dp),
        tint = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
    )
}
