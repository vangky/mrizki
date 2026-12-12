package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.RunwayFormatters
import com.example.model.ScenarioPreset
import com.example.ui.components.BurnVsGrossProfitChartCard
import com.example.ui.components.CashRunwayChartCard
import com.example.ui.components.NetBurnBarChartCard
import com.example.ui.components.ParameterSliderCard
import com.example.ui.theme.LocalRunwayColors
import com.example.ui.theme.MonoMetricLarge
import com.example.ui.theme.MonoMetricMedium
import com.example.ui.theme.MonoMetricSmall
import com.example.viewmodel.RunwayUiState
import com.example.viewmodel.RunwayViewModel

@Composable
fun CockpitScreen(
    uiState: RunwayUiState,
    viewModel: RunwayViewModel,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val runwayColors = LocalRunwayColors.current
    val sim = uiState.simulation
    val inputs = uiState.inputs

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("cockpit_screen"),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Executive Runway Hero Card
        item {
            Column(modifier = Modifier.widthIn(max = 760.dp)) {
                RunwayHeroBanner(uiState = uiState)
            }
        }

        // Scenario Presets + Pin Baseline
        item {
            Column(modifier = Modifier.widthIn(max = 760.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = uiState.pinnedBaseline != null,
                        onClick = { viewModel.toggleBaselinePin() },
                        label = {
                            Text(if (uiState.pinnedBaseline == null) "Pin Baseline" else "Baseline Pinned")
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = if (uiState.pinnedBaseline != null) {
                                    Icons.Rounded.Bookmark
                                } else {
                                    Icons.Rounded.BookmarkBorder
                                },
                                contentDescription = "Pin baseline for comparison",
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        modifier = Modifier.testTag("pin_baseline_chip")
                    )

                    ScenarioPreset.entries.forEach { preset ->
                        FilterChip(
                            selected = uiState.activePreset == preset,
                            onClick = { viewModel.applyPreset(preset) },
                            label = { Text(preset.title) },
                            modifier = Modifier.testTag("preset_${preset.name.lowercase()}"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }
            }
        }

        // Horizon selector + Cash Runway Trajectory Chart
        item {
            Column(modifier = Modifier.widthIn(max = 760.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Projection Horizon",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(12, 18, 24, 36).forEach { months ->
                            val selected = inputs.horizonMonths == months
                            Surface(
                                onClick = { viewModel.updateHorizonMonths(months) },
                                shape = RoundedCornerShape(8.dp),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) MaterialTheme.colorScheme.primary else runwayColors.hairline
                                ),
                                modifier = Modifier.testTag("horizon_${months}m")
                            ) {
                                Text(
                                    text = "${months}M",
                                    style = MonoMetricSmall,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                CashRunwayChartCard(
                    simulation = sim,
                    baseline = uiState.pinnedBaseline,
                    selectedMonthIndex = uiState.selectedMonthIndex,
                    onSelectMonth = { viewModel.selectMonth(it) }
                )
            }
        }

        // Quick Levers right below Cash Chart for instant live modeling
        item {
            Column(
                modifier = Modifier.widthIn(max = 760.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Live Sensitivity Levers",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )

                ParameterSliderCard(
                    label = "Starting Cash",
                    formattedValue = RunwayFormatters.formatCompactCurrency(inputs.startingCash),
                    value = inputs.startingCash.toFloat(),
                    valueRange = 50_000f..5_000_000f,
                    onValueChange = { viewModel.updateStartingCash(it.toDouble()) },
                    accentColor = runwayColors.cashLine,
                    testTagPrefix = "quick_cash",
                    rawEditableValue = inputs.startingCash.toLong().toString(),
                    onDirectValueCommit = { viewModel.updateStartingCash(it) }
                )

                ParameterSliderCard(
                    label = "Monthly New MRR Growth",
                    subtitle = "Compounding gross expansion + new logos",
                    formattedValue = RunwayFormatters.formatPercent(inputs.monthlyNewMrrGrowthPct),
                    value = inputs.monthlyNewMrrGrowthPct.toFloat(),
                    valueRange = 0f..30f,
                    onValueChange = { viewModel.updateMonthlyGrowthPct(it.toDouble()) },
                    accentColor = runwayColors.growth,
                    testTagPrefix = "quick_growth"
                )

                ParameterSliderCard(
                    label = "Monthly Churn Rate",
                    subtitle = "Net monthly growth: ${
                        RunwayFormatters.formatPercent(
                            sim.unitEconomics.netMonthlyGrowthPct,
                            showPlus = true
                        )
                    }",
                    formattedValue = RunwayFormatters.formatPercent(inputs.monthlyChurnPct),
                    value = inputs.monthlyChurnPct.toFloat(),
                    valueRange = 0f..15f,
                    onValueChange = { viewModel.updateMonthlyChurnPct(it.toDouble()) },
                    accentColor = runwayColors.burn,
                    testTagPrefix = "quick_churn"
                )
            }
        }

        // Burn vs Gross Profit Chart
        item {
            Column(modifier = Modifier.widthIn(max = 760.dp)) {
                BurnVsGrossProfitChartCard(
                    simulation = sim,
                    selectedMonthIndex = uiState.selectedMonthIndex,
                    onSelectMonth = { viewModel.selectMonth(it) }
                )
            }
        }

        // Net Burn Bar Chart
        item {
            Column(modifier = Modifier.widthIn(max = 760.dp)) {
                NetBurnBarChartCard(
                    projections = sim.projections,
                    selectedMonthIndex = uiState.selectedMonthIndex,
                    onSelectMonth = { viewModel.selectMonth(it) }
                )
            }
        }
    }
}

@Composable
private fun RunwayHeroBanner(uiState: RunwayUiState) {
    val runwayColors = LocalRunwayColors.current
    val sim = uiState.simulation
    val baseline = uiState.pinnedBaseline

    val statusColor = when {
        sim.isDefaultAlive -> runwayColors.growth
        (sim.runwayMonths ?: 99.0) < 9.0 -> runwayColors.burn
        (sim.runwayMonths ?: 99.0) < 15.0 -> runwayColors.watch
        else -> runwayColors.cashLine
    }

    val statusBadgeText = when {
        sim.isDefaultAlive -> "DEFAULT ALIVE"
        (sim.runwayMonths ?: 99.0) < 9.0 -> "CRITICAL RUNWAY"
        (sim.runwayMonths ?: 99.0) < 15.0 -> "RAISE SOON"
        else -> "HEALTHY BUFFER"
    }

    val deltaRunwayText = if (baseline != null && sim.runwayMonths != null && baseline.runwayMonths != null) {
        val diff = sim.runwayMonths - baseline.runwayMonths
        if (kotlin.math.abs(diff) >= 0.05) {
            val sign = if (diff > 0) "+" else ""
            "$sign${String.format(java.util.Locale.US, "%.1f", diff)} mo vs baseline"
        } else null
    } else null

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("runway_hero_card"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, runwayColors.hairline),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "RUNWAY PROJECTION",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = if (sim.isDefaultAlive) {
                                "Default Alive"
                            } else {
                                RunwayFormatters.formatMonths(sim.runwayMonths)
                            },
                            style = MonoMetricLarge.copy(
                                fontSize = MaterialTheme.typography.displaySmall.fontSize
                            ),
                            color = statusColor,
                            modifier = Modifier.testTag("hero_runway_value")
                        )
                        if (deltaRunwayText != null) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = deltaRunwayText,
                                style = MonoMetricSmall,
                                color = if (deltaRunwayText.startsWith("+")) runwayColors.growth else runwayColors.burn,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = statusColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = statusBadgeText,
                        style = MonoMetricSmall.copy(fontWeight = FontWeight.Bold),
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HeroStatTile(
                    icon = Icons.Rounded.Schedule,
                    label = "Zero-Cash Date",
                    value = sim.zeroCashDateLabel,
                    accent = if (sim.isDefaultAlive) runwayColors.growth else runwayColors.burn,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hero_zero_cash_tile")
                )
                HeroStatTile(
                    icon = Icons.Rounded.CheckCircle,
                    label = "Break-Even",
                    value = sim.breakEvenMonthLabel,
                    accent = if (sim.breakEvenMonth != null) runwayColors.growth else runwayColors.watch,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hero_breakeven_tile")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HeroStatTile(
                    icon = Icons.Rounded.LocalFireDepartment,
                    label = "Current Net Burn",
                    value = if (sim.currentNetBurn <= 0.0) {
                        "+${RunwayFormatters.formatCompactCurrency(-sim.currentNetBurn)}/mo"
                    } else {
                        "${RunwayFormatters.formatCompactCurrency(sim.currentNetBurn)}/mo"
                    },
                    accent = if (sim.currentNetBurn <= 0.0) runwayColors.growth else runwayColors.burn,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hero_current_burn_tile")
                )
                HeroStatTile(
                    icon = Icons.Rounded.TrendingUp,
                    label = "Peak Monthly Burn",
                    value = "${RunwayFormatters.formatCompactCurrency(sim.peakMonthlyBurn)} · ${sim.peakBurnMonthLabel.substringBefore(" ")}",
                    accent = runwayColors.watch,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hero_peak_burn_tile")
                )
            }
        }
    }
}

@Composable
private fun HeroStatTile(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val runwayColors = LocalRunwayColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = runwayColors.subtleSurface
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MonoMetricMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}
