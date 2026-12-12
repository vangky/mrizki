package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.HealthStatus
import com.example.model.MonthlyProjection
import com.example.model.RunwayFormatters
import com.example.ui.components.HealthBadge
import com.example.ui.theme.LocalRunwayColors
import com.example.ui.theme.MonoMetricLarge
import com.example.ui.theme.MonoMetricMedium
import com.example.ui.theme.MonoMetricSmall
import com.example.viewmodel.RunwayUiState

@Composable
fun MetricsScreen(
    uiState: RunwayUiState,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val runwayColors = LocalRunwayColors.current
    val sim = uiState.simulation
    val ue = sim.unitEconomics

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("metrics_screen"),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 28.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // SaaS Unit Economics Scorecard
        item {
            Column(
                modifier = Modifier.widthIn(max = 760.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "SaaS Unit Economics",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Real-time capital efficiency & cohort payback benchmarks",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    UnitMetricCard(
                        title = "LTV : CAC",
                        value = RunwayFormatters.formatMultiple(ue.ltvCacRatio),
                        subtitle = "LTV ${RunwayFormatters.formatCompactCurrency(ue.ltv)} · Target ≥ 3.0x",
                        status = ue.ltvCacStatus,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("metric_ltv_cac")
                    )
                    UnitMetricCard(
                        title = "CAC Payback",
                        value = "${String.format(java.util.Locale.US, "%.1f", ue.cacPaybackMonths)} mo",
                        subtitle = "Gross-margin adjusted",
                        status = ue.paybackStatus,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("metric_payback")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    UnitMetricCard(
                        title = "Burn Multiple",
                        value = RunwayFormatters.formatMultiple(ue.burnMultiple),
                        subtitle = "Net Burn / Net New ARR",
                        status = ue.burnMultipleStatus,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("metric_burn_multiple")
                    )
                    UnitMetricCard(
                        title = "Rule of 40",
                        value = RunwayFormatters.formatPercent(ue.ruleOf40, decimals = 0, showPlus = true),
                        subtitle = "Growth + Operating Margin",
                        status = ue.ruleOf40Status,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("metric_rule_of_40")
                    )
                }

                // ARR Progression Summary Strip
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, runwayColors.hairline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Current Run-Rate ARR",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = RunwayFormatters.formatCompactCurrency(ue.currentArr),
                                style = MonoMetricMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Net MoM Growth",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = RunwayFormatters.formatPercent(ue.netMonthlyGrowthPct, showPlus = true),
                                style = MonoMetricMedium,
                                color = if (ue.netMonthlyGrowthPct >= 0) runwayColors.growth else runwayColors.burn
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "M${uiState.inputs.horizonMonths} ARR",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = RunwayFormatters.formatCompactCurrency(ue.endingArr),
                                style = MonoMetricMedium,
                                color = runwayColors.growth
                            )
                        }
                    }
                }
            }
        }

        // Month-by-Month Ledger Header
        item {
            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .padding(top = 6.dp)
            ) {
                Text(
                    text = "Monthly Financial Ledger",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Highlighted rows mark Break-Even (green) and Zero-Cash (red)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp),
                    color = runwayColors.subtleSurface,
                    border = BorderStroke(1.dp, runwayColors.hairline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Month",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1.1f)
                        )
                        Text(
                            text = "MRR",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "OpEx",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "Burn",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "Cash",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(1.1f)
                        )
                    }
                }
            }
        }

        items(sim.projections, key = { it.monthIndex }) { row ->
            val isBreakEvenRow = sim.breakEvenMonth == row.monthIndex
            val isZeroCashRow = sim.zeroCashMonth != null &&
                row.monthIndex > 0 &&
                row.endingCash <= 0.0 &&
                row.startingCash > 0.0

            LedgerMonthRow(
                projection = row,
                isBreakEven = isBreakEvenRow,
                isZeroCash = isZeroCashRow,
                modifier = Modifier.widthIn(max = 760.dp)
            )
        }
    }
}

@Composable
private fun UnitMetricCard(
    title: String,
    value: String,
    subtitle: String,
    status: HealthStatus,
    modifier: Modifier = Modifier
) {
    val runwayColors = LocalRunwayColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, runwayColors.hairline)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                HealthBadge(status = status)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MonoMetricLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun LedgerMonthRow(
    projection: MonthlyProjection,
    isBreakEven: Boolean,
    isZeroCash: Boolean,
    modifier: Modifier = Modifier
) {
    val runwayColors = LocalRunwayColors.current
    val rowBg = when {
        isZeroCash -> runwayColors.burnContainer.copy(alpha = 0.55f)
        isBreakEven -> runwayColors.growthContainer.copy(alpha = 0.55f)
        else -> MaterialTheme.colorScheme.surface
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(rowBg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1.1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = projection.shortLabel,
                        style = MonoMetricSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (projection.newHiresThisMonth.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .background(
                                    MaterialTheme.colorScheme.primaryContainer,
                                    RoundedCornerShape(4.dp)
                                )
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "+${projection.newHiresThisMonth.sumOf { it.headcount }}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
                Text(
                    text = "${projection.calendarLabel} · ${projection.totalHeadcount}p",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = RunwayFormatters.formatCompactCurrency(projection.mrr),
                style = MonoMetricSmall,
                color = runwayColors.growth,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = RunwayFormatters.formatCompactCurrency(projection.totalOpEx),
                style = MonoMetricSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = if (projection.netBurn <= 0.0) {
                    "+${RunwayFormatters.formatCompactCurrency(-projection.netBurn)}"
                } else {
                    "-${RunwayFormatters.formatCompactCurrency(projection.netBurn)}"
                },
                style = MonoMetricSmall,
                color = if (projection.netBurn <= 0.0) runwayColors.growth else runwayColors.burn,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = RunwayFormatters.formatCompactCurrency(projection.endingCash),
                style = MonoMetricSmall.copy(fontWeight = FontWeight.Bold),
                color = if (projection.endingCash >= 0.0) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    runwayColors.burn
                },
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1.1f)
            )
        }
        HorizontalDivider(color = runwayColors.hairline, thickness = 0.75.dp)
    }
}
