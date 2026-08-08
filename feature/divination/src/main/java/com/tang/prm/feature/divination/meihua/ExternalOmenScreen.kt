@file:OptIn(ExperimentalMaterial3Api::class)

package com.tang.prm.feature.divination.meihua

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.tang.prm.feature.divination.components.StepIndicator
import com.tang.prm.ui.navigation.DivinationRoute
import com.tang.prm.ui.navigation.MeihuaResultRoute
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalSpacingToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

@Composable
fun ExternalOmenScreen(
    navController: NavController,
    viewModel: DivinationViewModel = hiltViewModel(
        viewModelStoreOwner = navController.getBackStackEntry(DivinationRoute)
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedCount = uiState.meihuaInput.externalSelections.size
    val canProceed = selectedCount >= 2 && uiState.meihuaInput.externalCount.toIntOrNull()?.let { it > 0 } == true
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val spacing = LocalSpacingToken.current
    val typography = LocalTypographyToken.current

    Column(modifier = Modifier.fillMaxSize()) {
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
            Text(
                text = "外应起卦",
                fontSize = 20.sp, // Phase3-Custom: 20sp 标题非标准档位
                fontWeight = FontWeight.Light, // Phase3-Custom: Light 字重少数派
                letterSpacing = 4.sp,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "观象取卦 · 至少选择两项",
                fontSize = Dimens.fontSizeSubtitle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                if (uiState.meihuaInput.externalSelections.isNotEmpty()) {
                    SelectedSummary(selections = uiState.meihuaInput.externalSelections)
                    Spacer(modifier = Modifier.height(12.dp))
                }

                com.tang.prm.engine.divination.data.ExternalOmenData.categories.forEachIndexed { index, category ->
                    CategoryCard(
                        category = category,
                        selected = uiState.meihuaInput.externalSelections[category.key],
                        onSelect = { option ->
                            viewModel.updateExternalSelection(
                                category.key,
                                if (uiState.meihuaInput.externalSelections[category.key]?.name == option.name) null else option
                            )
                        }
                    )
                    if (index < com.tang.prm.engine.divination.data.ExternalOmenData.categories.size - 1) {
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                CountSection(
                    count = uiState.meihuaInput.externalCount,
                    onCountChange = { viewModel.updateExternalCount(it) }
                )

                Spacer(modifier = Modifier.height(20.dp))
            }

            OutlinedButton(
                onClick = {
                    if (canProceed) {
                        viewModel.generateMeihuaResult()
                        navController.navigate(MeihuaResultRoute)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = shapes.button,
                enabled = canProceed,
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (canProceed) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                    contentColor = MaterialTheme.colorScheme.surface,
                    disabledContainerColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                border = BorderStroke(borders.thin, MaterialTheme.colorScheme.onSurface)
            ) {
                Text(
                    text = if (canProceed) "起卦 →" else "请选择至少两项并输入数量",
                    fontFamily = FontFamily.Monospace,
                    fontSize = Dimens.fontSizeBody,
                    fontWeight = typography.weightMedium
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
