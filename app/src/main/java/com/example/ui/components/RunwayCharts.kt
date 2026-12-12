package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MonthlyProjection
import com.example.model.RunwayFormatters
import com.example.model.RunwaySimulationResult
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalRunwayColors
import com.example.ui.theme.MonoMetricSmall
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
fun CashRunwayChartCard(
    simulation: RunwaySimulationResult,
    baseline: RunwaySimulationResult?,
    selectedMonthIndex: Int?,
    onSelectMonth: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    val runwayColors = LocalRunwayColors.current
    val projections = simulation.projections
    if (projections.isEmpty()) return

    val inspected = selectedMonthIndex?.let { projections.getOrNull(it) } ?: projections.last()
    val axisStyle = TextStyle(
        fontFamily = JetBrainsMonoFamily,
        fontSize = 10.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    val textMeasurer = rememberTextMeasurer()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("cash_runway_chart_card"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, runwayColors.hairline),
        tonalElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Cash Balance Trajectory",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (selectedMonthIndex != null) {
                            "${inspected.shortLabel} (${inspected.calendarLabel}) · ${inspected.totalHeadcount} team"
                        } else {
                            "Drag chart to inspect monthly cash & burn"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (inspected.endingCash >= 0.0) {
                        runwayColors.subtleSurface
                    } else {
                        runwayColors.burnContainer
                    }
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = RunwayFormatters.formatCompactCurrency(inspected.endingCash),
                            style = MonoMetricSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (inspected.endingCash >= 0.0) {
                                runwayColors.cashLine
                            } else {
                                runwayColors.burn
                            }
                        )
                        Text(
                            text = if (inspected.netBurn <= 0.0) {
                                "+${RunwayFormatters.formatCompactCurrency(-inspected.netBurn)}/mo"
                            } else {
                                "-${RunwayFormatters.formatCompactCurrency(inspected.netBurn)}/mo"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (inspected.netBurn <= 0.0) {
                                runwayColors.growth
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val allCashValues = remember(projections, baseline) {
                val list = projections.map { it.endingCash }.toMutableList()
                baseline?.projections?.forEach { list.add(it.endingCash) }
                list.add(0.0)
                list
            }
            val rawMin = allCashValues.minOrNull() ?: 0.0
            val rawMax = max(allCashValues.maxOrNull() ?: 100_000.0, 100_000.0)
            val paddingRange = (rawMax - rawMin).coerceAtLeast(10_000.0) * 0.1
            val minCash = min(0.0, rawMin - paddingRange * 0.4)
            val maxCash = rawMax + paddingRange

            val primaryLineColor = runwayColors.cashLine
            val baselineColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
            val zeroLineColor = runwayColors.burn.copy(alpha = 0.7f)
            val gridColor = runwayColors.hairline
            val breakEvenColor = runwayColors.growth
            val zeroCashColor = runwayColors.burn
            val surfaceColor = MaterialTheme.colorScheme.surface

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("cash_runway_canvas")
                        .pointerInput(projections.size) {
                            detectTapGestures { offset ->
                                val leftPad = 56.dp.toPx()
                                val rightPad = 14.dp.toPx()
                                val chartW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                                val ratio = ((offset.x - leftPad) / chartW).coerceIn(0f, 1f)
                                val idx = (ratio * (projections.size - 1)).roundToInt()
                                onSelectMonth(if (selectedMonthIndex == idx) null else idx)
                            }
                        }
                        .pointerInput(projections.size) {
                            detectHorizontalDragGestures(
                                onDragEnd = {},
                                onHorizontalDrag = { change, _ ->
                                    change.consume()
                                    val leftPad = 56.dp.toPx()
                                    val rightPad = 14.dp.toPx()
                                    val chartW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                                    val ratio = ((change.position.x - leftPad) / chartW).coerceIn(0f, 1f)
                                    val idx = (ratio * (projections.size - 1)).roundToInt()
                                    onSelectMonth(idx)
                                }
                            )
                        }
                ) {
                    val leftPad = 56.dp.toPx()
                    val rightPad = 14.dp.toPx()
                    val topPad = 12.dp.toPx()
                    val bottomPad = 26.dp.toPx()
                    val chartW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                    val chartH = (size.height - topPad - bottomPad).coerceAtLeast(1f)

                    fun xForMonth(index: Float): Float {
                        val denom = (projections.size - 1).coerceAtLeast(1)
                        return leftPad + (index / denom) * chartW
                    }

                    fun yForCash(cash: Double): Float {
                        val range = (maxCash - minCash).coerceAtLeast(1.0)
                        val norm = ((cash - minCash) / range).toFloat()
                        return topPad + chartH * (1f - norm)
                    }

                    // Horizontal grid lines + Y labels
                    val steps = 4
                    for (i in 0..steps) {
                        val frac = i / steps.toFloat()
                        val value = minCash + (maxCash - minCash) * frac
                        val y = yForCash(value)
                        drawLine(
                            color = gridColor,
                            start = Offset(leftPad, y),
                            end = Offset(leftPad + chartW, y),
                            strokeWidth = 1.dp.toPx()
                        )
                        val label = RunwayFormatters.formatCompactCurrency(value)
                        val measured = textMeasurer.measure(label, style = axisStyle)
                        drawText(
                            textLayoutResult = measured,
                            topLeft = Offset(
                                x = (leftPad - measured.size.width - 6.dp.toPx()).coerceAtLeast(0f),
                                y = (y - measured.size.height / 2f).coerceIn(0f, size.height - measured.size.height)
                            )
                        )
                    }

                    // Zero cash horizontal threshold line
                    val zeroY = yForCash(0.0)
                    drawLine(
                        color = zeroLineColor,
                        start = Offset(leftPad, zeroY),
                        end = Offset(leftPad + chartW, zeroY),
                        strokeWidth = 1.4.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                    )

                    // X-axis month labels
                    val xTickIndices = buildList {
                        val last = projections.lastIndex
                        val step = when {
                            last <= 12 -> 3
                            last <= 24 -> 6
                            else -> 9
                        }
                        var cur = 0
                        while (cur < last) {
                            add(cur)
                            cur += step
                        }
                        if (last > 0) add(last)
                    }
                    xTickIndices.forEach { idx ->
                        val label = projections[idx].shortLabel
                        val measured = textMeasurer.measure(label, style = axisStyle)
                        val x = xForMonth(idx.toFloat()) - measured.size.width / 2f
                        drawText(
                            textLayoutResult = measured,
                            topLeft = Offset(
                                x = x.coerceIn(leftPad, size.width - measured.size.width),
                                y = topPad + chartH + 6.dp.toPx()
                            )
                        )
                    }

                    // Optional pinned baseline dashed curve
                    baseline?.projections?.take(projections.size)?.let { baseList ->
                        if (baseList.size > 1) {
                            val basePath = Path()
                            baseList.forEachIndexed { idx, point ->
                                val px = xForMonth(idx.toFloat())
                                val py = yForCash(point.endingCash)
                                if (idx == 0) basePath.moveTo(px, py) else basePath.lineTo(px, py)
                            }
                            drawPath(
                                path = basePath,
                                color = baselineColor,
                                style = Stroke(
                                    width = 2.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)),
                                    cap = StrokeCap.Round
                                )
                            )
                        }
                    }

                    // Primary Cash Area & Line
                    val linePath = Path()
                    val areaPath = Path()
                    projections.forEachIndexed { idx, point ->
                        val px = xForMonth(idx.toFloat())
                        val py = yForCash(point.endingCash)
                        if (idx == 0) {
                            linePath.moveTo(px, py)
                            areaPath.moveTo(px, zeroY.coerceIn(topPad, topPad + chartH))
                            areaPath.lineTo(px, py)
                        } else {
                            linePath.lineTo(px, py)
                            areaPath.lineTo(px, py)
                        }
                    }
                    val lastX = xForMonth(projections.lastIndex.toFloat())
                    areaPath.lineTo(lastX, zeroY.coerceIn(topPad, topPad + chartH))
                    areaPath.close()

                    drawPath(
                        path = areaPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                primaryLineColor.copy(alpha = 0.25f),
                                primaryLineColor.copy(alpha = 0.02f)
                            ),
                            startY = topPad,
                            endY = topPad + chartH
                        )
                    )

                    drawPath(
                        path = linePath,
                        color = primaryLineColor,
                        style = Stroke(
                            width = 3.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )

                    // Break-Even marker if inside visible horizon
                    val beMonth = simulation.breakEvenMonth
                    if (beMonth != null && beMonth in 1..projections.lastIndex) {
                        val beX = xForMonth(beMonth.toFloat())
                        val beY = yForCash(projections[beMonth].endingCash)
                        drawLine(
                            color = breakEvenColor.copy(alpha = 0.65f),
                            start = Offset(beX, topPad),
                            end = Offset(beX, topPad + chartH),
                            strokeWidth = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
                        )
                        drawCircle(color = surfaceColor, radius = 6.dp.toPx(), center = Offset(beX, beY))
                        drawCircle(color = breakEvenColor, radius = 4.2.dp.toPx(), center = Offset(beX, beY))
                    }

                    // Zero-Cash marker if inside visible horizon
                    val zcMonth = simulation.zeroCashMonth
                    if (zcMonth != null && zcMonth <= projections.lastIndex.toDouble()) {
                        val zcX = xForMonth(zcMonth.toFloat())
                        drawLine(
                            color = zeroCashColor.copy(alpha = 0.75f),
                            start = Offset(zcX, topPad),
                            end = Offset(zcX, topPad + chartH),
                            strokeWidth = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
                        )
                        drawCircle(color = surfaceColor, radius = 6.dp.toPx(), center = Offset(zcX, zeroY))
                        drawCircle(color = zeroCashColor, radius = 4.5.dp.toPx(), center = Offset(zcX, zeroY))
                    }

                    // Active scrubbed month indicator
                    if (selectedMonthIndex != null && selectedMonthIndex in projections.indices) {
                        val selX = xForMonth(selectedMonthIndex.toFloat())
                        val selY = yForCash(projections[selectedMonthIndex].endingCash)
                        drawLine(
                            color = primaryLineColor.copy(alpha = 0.5f),
                            start = Offset(selX, topPad),
                            end = Offset(selX, topPad + chartH),
                            strokeWidth = 1.5.dp.toPx()
                        )
                        drawCircle(color = surfaceColor, radius = 7.dp.toPx(), center = Offset(selX, selY))
                        drawCircle(color = primaryLineColor, radius = 4.5.dp.toPx(), center = Offset(selX, selY))
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Legend strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ChartLegendDot(color = primaryLineColor, label = "Cash")
                if (baseline != null) {
                    ChartLegendDot(color = baselineColor, label = "Baseline")
                }
                if (simulation.breakEvenMonth != null && simulation.breakEvenMonth <= projections.lastIndex) {
                    ChartLegendDot(color = breakEvenColor, label = "Break-Even M${simulation.breakEvenMonth}")
                }
                if (simulation.zeroCashMonth != null && simulation.zeroCashMonth <= projections.lastIndex) {
                    ChartLegendDot(
                        color = zeroCashColor,
                        label = "Zero Cash ${RunwayFormatters.formatMonths(simulation.zeroCashMonth)}"
                    )
                }
            }
        }
    }
}

@Composable
fun BurnVsGrossProfitChartCard(
    simulation: RunwaySimulationResult,
    selectedMonthIndex: Int?,
    onSelectMonth: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    val runwayColors = LocalRunwayColors.current
    val projections = simulation.projections
    if (projections.isEmpty()) return

    val inspected = selectedMonthIndex?.let { projections.getOrNull(it) } ?: projections.last()
    val axisStyle = TextStyle(
        fontFamily = JetBrainsMonoFamily,
        fontSize = 10.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    val textMeasurer = rememberTextMeasurer()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("burn_vs_mrr_chart_card"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, runwayColors.hairline),
        tonalElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "OpEx Burn vs. Gross Profit",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Step-ups show planned hires · Crossover = Break-Even",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "MRR ${RunwayFormatters.formatCompactCurrency(inspected.mrr)}",
                        style = MonoMetricSmall.copy(fontWeight = FontWeight.Bold),
                        color = runwayColors.growth
                    )
                    Text(
                        text = "OpEx ${RunwayFormatters.formatCompactCurrency(inspected.totalOpEx)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = runwayColors.burn
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val maxY = remember(projections) {
                max(
                    projections.maxOfOrNull { max(it.totalOpEx, it.mrr) } ?: 50_000.0,
                    25_000.0
                ) * 1.12
            }

            val opExColor = runwayColors.burn
            val grossProfitColor = runwayColors.growth
            val mrrColor = runwayColors.cashLine.copy(alpha = 0.55f)
            val gridColor = runwayColors.hairline
            val surfaceColor = MaterialTheme.colorScheme.surface
            val scrubLineColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(195.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("burn_vs_mrr_canvas")
                        .pointerInput(projections.size) {
                            detectTapGestures { offset ->
                                val leftPad = 52.dp.toPx()
                                val rightPad = 14.dp.toPx()
                                val chartW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                                val ratio = ((offset.x - leftPad) / chartW).coerceIn(0f, 1f)
                                val idx = (ratio * (projections.size - 1)).roundToInt()
                                onSelectMonth(if (selectedMonthIndex == idx) null else idx)
                            }
                        }
                        .pointerInput(projections.size) {
                            detectHorizontalDragGestures { change, _ ->
                                change.consume()
                                val leftPad = 52.dp.toPx()
                                val rightPad = 14.dp.toPx()
                                val chartW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                                val ratio = ((change.position.x - leftPad) / chartW).coerceIn(0f, 1f)
                                val idx = (ratio * (projections.size - 1)).roundToInt()
                                onSelectMonth(idx)
                            }
                        }
                ) {
                    val leftPad = 52.dp.toPx()
                    val rightPad = 14.dp.toPx()
                    val topPad = 10.dp.toPx()
                    val bottomPad = 24.dp.toPx()
                    val chartW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                    val chartH = (size.height - topPad - bottomPad).coerceAtLeast(1f)

                    fun xFor(idx: Int): Float {
                        val denom = (projections.size - 1).coerceAtLeast(1)
                        return leftPad + (idx.toFloat() / denom) * chartW
                    }

                    fun yFor(amount: Double): Float {
                        val norm = (amount / maxY).toFloat().coerceIn(0f, 1f)
                        return topPad + chartH * (1f - norm)
                    }

                    for (i in 0..3) {
                        val valTick = maxY * (i / 3.0)
                        val y = yFor(valTick)
                        drawLine(
                            color = gridColor,
                            start = Offset(leftPad, y),
                            end = Offset(leftPad + chartW, y),
                            strokeWidth = 1.dp.toPx()
                        )
                        val measured = textMeasurer.measure(
                            RunwayFormatters.formatCompactCurrency(valTick),
                            style = axisStyle
                        )
                        drawText(
                            textLayoutResult = measured,
                            topLeft = Offset(
                                x = (leftPad - measured.size.width - 6.dp.toPx()).coerceAtLeast(0f),
                                y = (y - measured.size.height / 2f).coerceIn(0f, size.height - measured.size.height)
                            )
                        )
                    }

                    val last = projections.lastIndex
                    val step = if (last <= 12) 3 else 6
                    for (idx in 0..last step step) {
                        val measured = textMeasurer.measure(projections[idx].shortLabel, style = axisStyle)
                        drawText(
                            textLayoutResult = measured,
                            topLeft = Offset(
                                x = (xFor(idx) - measured.size.width / 2f).coerceIn(leftPad, size.width - measured.size.width),
                                y = topPad + chartH + 5.dp.toPx()
                            )
                        )
                    }

                    // MRR dotted line
                    val mrrPath = Path()
                    // Gross Profit line
                    val gpPath = Path()
                    // Stepped OpEx path
                    val opExPath = Path()

                    projections.forEachIndexed { idx, p ->
                        val px = xFor(idx)
                        val pyMrr = yFor(p.mrr)
                        val pyGp = yFor(p.grossProfit)
                        val pyOpEx = yFor(p.totalOpEx)

                        if (idx == 0) {
                            mrrPath.moveTo(px, pyMrr)
                            gpPath.moveTo(px, pyGp)
                            opExPath.moveTo(px, pyOpEx)
                        } else {
                            mrrPath.lineTo(px, pyMrr)
                            gpPath.lineTo(px, pyGp)
                            // Stepped horizontal-then-vertical jump for hires
                            val prevOpExY = yFor(projections[idx - 1].totalOpEx)
                            opExPath.lineTo(px, prevOpExY)
                            opExPath.lineTo(px, pyOpEx)
                        }
                    }

                    drawPath(
                        path = mrrPath,
                        color = mrrColor,
                        style = Stroke(
                            width = 1.8.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
                        )
                    )

                    drawPath(
                        path = opExPath,
                        color = opExColor,
                        style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )

                    drawPath(
                        path = gpPath,
                        color = grossProfitColor,
                        style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )

                    // Dots on months where new hires start
                    projections.forEachIndexed { idx, p ->
                        if (p.newHiresThisMonth.isNotEmpty()) {
                            val hx = xFor(idx)
                            val hy = yFor(p.totalOpEx)
                            drawCircle(color = surfaceColor, radius = 4.5.dp.toPx(), center = Offset(hx, hy))
                            drawCircle(color = opExColor, radius = 3.dp.toPx(), center = Offset(hx, hy))
                        }
                    }

                    if (selectedMonthIndex != null && selectedMonthIndex in projections.indices) {
                        val selX = xFor(selectedMonthIndex)
                        drawLine(
                            color = scrubLineColor,
                            start = Offset(selX, topPad),
                            end = Offset(selX, topPad + chartH),
                            strokeWidth = 1.4.dp.toPx()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ChartLegendDot(color = opExColor, label = "Total OpEx")
                ChartLegendDot(color = grossProfitColor, label = "Gross Profit")
                ChartLegendDot(color = mrrColor, label = "Total MRR")
            }
        }
    }
}

@Composable
fun NetBurnBarChartCard(
    projections: List<MonthlyProjection>,
    selectedMonthIndex: Int?,
    onSelectMonth: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    val runwayColors = LocalRunwayColors.current
    if (projections.size < 2) return
    val visible = projections.drop(1) // M1..horizon
    val inspected = selectedMonthIndex?.let { projections.getOrNull(it) } ?: visible.first()

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, runwayColors.hairline),
        tonalElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Monthly Net Cash Flow",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Burn below zero · Surplus above zero",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "${inspected.shortLabel}: ${
                        if (inspected.netBurn <= 0.0) {
                            "+${RunwayFormatters.formatCompactCurrency(-inspected.netBurn)}"
                        } else {
                            "-${RunwayFormatters.formatCompactCurrency(inspected.netBurn)}"
                        }
                    }",
                    style = MonoMetricSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (inspected.netBurn <= 0.0) runwayColors.growth else runwayColors.burn
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            val maxAbsFlow = remember(visible) {
                max(visible.maxOfOrNull { kotlin.math.abs(it.netBurn) } ?: 50_000.0, 10_000.0) * 1.15
            }
            val burnColor = runwayColors.burn
            val surplusColor = runwayColors.growth
            val axisColor = runwayColors.hairline

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .pointerInput(visible.size) {
                        detectTapGestures { offset ->
                            val idx = ((offset.x / size.width.coerceAtLeast(1)) * visible.size)
                                .toInt()
                                .coerceIn(0, visible.lastIndex) + 1
                            onSelectMonth(if (selectedMonthIndex == idx) null else idx)
                        }
                    }
            ) {
                val midY = size.height / 2f
                drawLine(
                    color = axisColor,
                    start = Offset(0f, midY),
                    end = Offset(size.width, midY),
                    strokeWidth = 1.2.dp.toPx()
                )
                val slotW = size.width / visible.size.toFloat()
                val barW = (slotW * 0.62f).coerceAtLeast(3.dp.toPx())

                visible.forEachIndexed { idx, month ->
                    val flow = -month.netBurn // positive = surplus, negative = burn
                    val barH = ((kotlin.math.abs(flow) / maxAbsFlow).toFloat() * (midY - 6.dp.toPx()))
                        .coerceAtLeast(2.dp.toPx())
                    val left = idx * slotW + (slotW - barW) / 2f
                    val isSelected = selectedMonthIndex == month.monthIndex
                    val baseColor = if (flow >= 0.0) surplusColor else burnColor
                    val color = if (selectedMonthIndex == null || isSelected) baseColor else baseColor.copy(alpha = 0.45f)

                    val top = if (flow >= 0.0) midY - barH else midY
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(left, top),
                        size = Size(barW, barH),
                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                    )
                }
            }
        }
    }
}

@Composable
private fun ChartLegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
