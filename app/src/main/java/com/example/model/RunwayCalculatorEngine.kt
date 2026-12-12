package com.example.model

import java.util.Calendar
import java.util.GregorianCalendar
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt

object RunwayCalculatorEngine {

    private const val MAX_SIMULATION_MONTHS = 120

    private val monthNames = listOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )

    fun formatCalendarMonth(startYear: Int, startMonthOfYear: Int, offsetMonths: Int): String {
        val totalMonths = (startYear * 12) + (startMonthOfYear - 1) + offsetMonths
        val year = totalMonths / 12
        val monthIdx = ((totalMonths % 12) + 12) % 12
        val shortYear = year % 100
        return "${monthNames[monthIdx]} '$shortYear"
    }

    fun formatFullMonthYear(startYear: Int, startMonthOfYear: Int, offsetMonths: Int): String {
        val totalMonths = (startYear * 12) + (startMonthOfYear - 1) + offsetMonths
        val year = totalMonths / 12
        val monthIdx = ((totalMonths % 12) + 12) % 12
        return "${monthNames[monthIdx]} $year"
    }

    fun simulate(inputs: StartupInputs): RunwaySimulationResult {
        val horizon = inputs.horizonMonths.coerceIn(6, 60)
        val simLimit = max(horizon, MAX_SIMULATION_MONTHS)
        val grossMargin = (inputs.grossMarginPct / 100.0).coerceIn(0.05, 1.0)
        val growthRate = (inputs.monthlyNewMrrGrowthPct / 100.0).coerceAtLeast(0.0)
        val churnRate = (inputs.monthlyChurnPct / 100.0).coerceIn(0.0, 0.99)
        val activeHires = inputs.plannedHires.filter { it.isEnabled }

        val allMonths = ArrayList<MonthlyProjection>(simLimit + 1)

        // Month 0: Current baseline state
        val m0GrossProfit = inputs.startingMrr * grossMargin
        val m0TotalOpEx = inputs.baseFixedOpEx + inputs.currentMonthlyPayroll
        val m0NetBurn = m0TotalOpEx - m0GrossProfit

        allMonths.add(
            MonthlyProjection(
                monthIndex = 0,
                calendarLabel = formatCalendarMonth(inputs.startYear, inputs.startMonthOfYear, 0),
                shortLabel = "Now",
                startingCash = inputs.startingCash,
                endingCash = inputs.startingCash,
                mrr = inputs.startingMrr,
                grossProfit = m0GrossProfit,
                newAndExpansionMrr = 0.0,
                churnedMrr = 0.0,
                existingPayroll = inputs.currentMonthlyPayroll,
                plannedHiresCost = 0.0,
                fixedOpEx = inputs.baseFixedOpEx,
                totalOpEx = m0TotalOpEx,
                netBurn = m0NetBurn,
                totalHeadcount = inputs.startingHeadcount,
                newHiresThisMonth = emptyList()
            )
        )

        var zeroCashMonth: Double? = if (inputs.startingCash <= 0.0) 0.0 else null
        var breakEvenMonth: Int? = if (m0NetBurn <= 0.0) 0 else null

        for (m in 1..simLimit) {
            val prev = allMonths[m - 1]
            val newMrr = prev.mrr * growthRate
            val churnedMrr = prev.mrr * churnRate
            val mrr = max(0.0, prev.mrr + newMrr - churnedMrr)
            val grossProfit = mrr * grossMargin

            val hiresActiveByM = activeHires.filter { it.startMonth <= m }
            val newHiresThisMonth = activeHires.filter { it.startMonth == m }
            val hiresCost = hiresActiveByM.sumOf { it.monthlyLoadedCost(inputs.payrollBurdenMultiplier) }
            val addedHeadcount = hiresActiveByM.sumOf { it.headcount }

            val totalOpEx = inputs.baseFixedOpEx + inputs.currentMonthlyPayroll + hiresCost
            val netBurn = totalOpEx - grossProfit
            val endingCash = prev.endingCash - netBurn

            if (zeroCashMonth == null && endingCash <= 0.0 && netBurn > 0.0) {
                val fraction = (prev.endingCash / netBurn).coerceIn(0.0, 1.0)
                zeroCashMonth = (m - 1) + fraction
            }

            if (breakEvenMonth == null && netBurn <= 0.0) {
                breakEvenMonth = m
            }

            allMonths.add(
                MonthlyProjection(
                    monthIndex = m,
                    calendarLabel = formatCalendarMonth(inputs.startYear, inputs.startMonthOfYear, m),
                    shortLabel = "M$m",
                    startingCash = prev.endingCash,
                    endingCash = endingCash,
                    mrr = mrr,
                    grossProfit = grossProfit,
                    newAndExpansionMrr = newMrr,
                    churnedMrr = churnedMrr,
                    existingPayroll = inputs.currentMonthlyPayroll,
                    plannedHiresCost = hiresCost,
                    fixedOpEx = inputs.baseFixedOpEx,
                    totalOpEx = totalOpEx,
                    netBurn = netBurn,
                    totalHeadcount = inputs.startingHeadcount + addedHeadcount,
                    newHiresThisMonth = newHiresThisMonth
                )
            )
        }

        // Check if break-even occurred strictly before zero-cash (Default Alive)
        val isDefaultAlive = when {
            inputs.startingCash <= 0.0 && m0NetBurn > 0.0 -> false
            breakEvenMonth != null && zeroCashMonth == null -> true
            breakEvenMonth != null && zeroCashMonth != null -> breakEvenMonth.toDouble() < zeroCashMonth
            else -> false
        }

        val effectiveZeroCash = if (isDefaultAlive) null else zeroCashMonth
        val zeroCashDateLabel = when {
            isDefaultAlive -> "Default Alive"
            effectiveZeroCash != null -> {
                val wholeMonth = effectiveZeroCash.toInt().coerceAtLeast(0)
                formatFullMonthYear(inputs.startYear, inputs.startMonthOfYear, wholeMonth)
            }
            else -> "> 10 Years"
        }

        val zeroCashExactDateLabel = when {
            isDefaultAlive -> "Default Alive"
            effectiveZeroCash != null -> formatExactDate(
                inputs.startYear,
                inputs.startMonthOfYear,
                effectiveZeroCash
            )
            else -> "> 10 Years"
        }

        val fundraiseTriggerLabel = when {
            isDefaultAlive -> "Optional (Default Alive)"
            effectiveZeroCash != null -> {
                val triggerMonth = effectiveZeroCash - 6.0
                if (triggerMonth <= 0.0) {
                    "Start Now"
                } else {
                    formatFullMonthYear(
                        inputs.startYear,
                        inputs.startMonthOfYear,
                        triggerMonth.toInt()
                    )
                }
            }
            else -> "> 9.5 Years"
        }

        val breakEvenLabel = when {
            breakEvenMonth == 0 -> "Profitable Now"
            breakEvenMonth != null -> {
                val date = formatCalendarMonth(inputs.startYear, inputs.startMonthOfYear, breakEvenMonth)
                "M$breakEvenMonth · $date"
            }
            else -> "> 10 Years"
        }

        val visibleProjections = allMonths.take(horizon + 1)
        val peakBurnMonth = visibleProjections.maxByOrNull { it.netBurn } ?: visibleProjections.first()

        // SaaS Unit Economics
        val netMonthlyGrowthRate = growthRate - churnRate
        val annualizedGrowthPct = ((1.0 + netMonthlyGrowthRate).pow(12) - 1.0) * 100.0
        val grossProfitPerAccount = inputs.arpa * grossMargin
        val ltv = if (churnRate > 0.0001) {
            grossProfitPerAccount / churnRate
        } else {
            grossProfitPerAccount * 60.0
        }
        val ltvCacRatio = if (inputs.cac > 0.0) ltv / inputs.cac else 0.0
        val ltvCacStatus = when {
            ltvCacRatio >= 5.0 -> HealthStatus.STRONG
            ltvCacRatio >= 3.0 -> HealthStatus.HEALTHY
            ltvCacRatio >= 1.5 -> HealthStatus.WATCH
            else -> HealthStatus.CRITICAL
        }

        val cacPayback = if (grossProfitPerAccount > 0.0) inputs.cac / grossProfitPerAccount else 99.0
        val paybackStatus = when {
            cacPayback <= 6.0 -> HealthStatus.STRONG
            cacPayback <= 12.0 -> HealthStatus.HEALTHY
            cacPayback <= 18.0 -> HealthStatus.WATCH
            else -> HealthStatus.CRITICAL
        }

        // Month 1 burn multiple: Net Burn / Net New ARR (annualized net new MRR)
        val m1 = visibleProjections.getOrNull(1) ?: visibleProjections.first()
        val netNewMrrM1 = m1.newAndExpansionMrr - m1.churnedMrr
        val netNewArrM1 = netNewMrrM1 * 12.0
        val burnMultiple = when {
            m1.netBurn <= 0.0 -> 0.0
            netNewArrM1 > 1.0 -> (m1.netBurn * 12.0) / netNewArrM1
            else -> null
        }
        val burnMultipleStatus = when {
            burnMultiple == null -> HealthStatus.CRITICAL
            burnMultiple <= 1.0 -> HealthStatus.STRONG
            burnMultiple <= 1.5 -> HealthStatus.HEALTHY
            burnMultiple <= 2.5 -> HealthStatus.WATCH
            else -> HealthStatus.CRITICAL
        }

        // Rule of 40 at M1 (Annualized Growth % + Operating Margin %)
        val operatingMarginPct = if (m1.mrr > 0.0) (-m1.netBurn / m1.mrr) * 100.0 else -100.0
        val ruleOf40 = annualizedGrowthPct + operatingMarginPct
        val ruleOf40Status = when {
            ruleOf40 >= 50.0 -> HealthStatus.STRONG
            ruleOf40 >= 40.0 -> HealthStatus.HEALTHY
            ruleOf40 >= 20.0 -> HealthStatus.WATCH
            else -> HealthStatus.CRITICAL
        }

        val unitEconomics = UnitEconomicsSummary(
            currentArr = inputs.startingMrr * 12.0,
            endingArr = visibleProjections.last().mrr * 12.0,
            netMonthlyGrowthPct = netMonthlyGrowthRate * 100.0,
            annualizedGrowthPct = annualizedGrowthPct,
            ltv = ltv,
            ltvCacRatio = ltvCacRatio,
            ltvCacStatus = ltvCacStatus,
            cacPaybackMonths = cacPayback,
            paybackStatus = paybackStatus,
            burnMultiple = burnMultiple,
            burnMultipleStatus = burnMultipleStatus,
            ruleOf40 = ruleOf40,
            ruleOf40Status = ruleOf40Status
        )

        val dailyNetBurn = m0NetBurn / 30.0
        val hourlyNetBurn = dailyNetBurn / 24.0
        val burnCoveragePct = if (m0TotalOpEx > 0.0) {
            (m0GrossProfit / m0TotalOpEx) * 100.0
        } else {
            100.0
        }

        return RunwaySimulationResult(
            projections = visibleProjections,
            runwayMonths = effectiveZeroCash,
            isDefaultAlive = isDefaultAlive,
            zeroCashMonth = effectiveZeroCash,
            zeroCashDateLabel = zeroCashDateLabel,
            zeroCashExactDateLabel = zeroCashExactDateLabel,
            fundraiseTriggerLabel = fundraiseTriggerLabel,
            breakEvenMonth = breakEvenMonth,
            breakEvenMonthLabel = breakEvenLabel,
            currentNetBurn = m0NetBurn,
            currentGrossBurn = m0TotalOpEx,
            currentGrossProfit = m0GrossProfit,
            dailyNetBurn = dailyNetBurn,
            hourlyNetBurn = hourlyNetBurn,
            burnCoveragePct = burnCoveragePct,
            peakMonthlyBurn = peakBurnMonth.netBurn,
            peakBurnMonthLabel = "${peakBurnMonth.shortLabel} (${peakBurnMonth.calendarLabel})",
            unitEconomics = unitEconomics
        )
    }

    private fun formatExactDate(startYear: Int, startMonthOfYear: Int, offsetMonths: Double): String {
        val clamped = offsetMonths.coerceAtLeast(0.0)
        val wholeMonths = clamped.toInt()
        val fraction = clamped - wholeMonths
        val cal = GregorianCalendar(startYear, startMonthOfYear - 1, 1)
        cal.add(Calendar.MONTH, wholeMonths)
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val day = (1 + (fraction * maxDay).roundToInt()).coerceIn(1, maxDay)
        val monthName = monthNames[cal.get(Calendar.MONTH)]
        val year = cal.get(Calendar.YEAR)
        return "$monthName $day, $year"
    }
}
