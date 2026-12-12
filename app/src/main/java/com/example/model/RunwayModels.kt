package com.example.model

enum class Department(val label: String, val shortCode: String) {
    ENGINEERING("Engineering", "ENG"),
    SALES("Sales & GTM", "GTM"),
    PRODUCT("Product & Design", "PRD"),
    MARKETING("Marketing", "MKT"),
    OPERATIONS("Ops & Finance", "OPS")
}

data class PlannedHire(
    val id: String,
    val roleTitle: String,
    val department: Department,
    val startMonth: Int,
    val annualSalary: Double,
    val headcount: Int = 1,
    val isEnabled: Boolean = true
) {
    fun monthlyLoadedCost(burdenMultiplier: Double): Double {
        return (annualSalary / 12.0) * burdenMultiplier * headcount
    }
}

data class StartupInputs(
    val startingCash: Double = 1_250_000.0,
    val startingHeadcount: Int = 4,
    val currentMonthlyPayroll: Double = 38_000.0,
    val baseFixedOpEx: Double = 14_000.0,
    val payrollBurdenMultiplier: Double = 1.20,
    val startingMrr: Double = 24_000.0,
    val monthlyNewMrrGrowthPct: Double = 11.5,
    val monthlyChurnPct: Double = 3.0,
    val grossMarginPct: Double = 82.0,
    val arpa: Double = 350.0,
    val cac: Double = 1_400.0,
    val horizonMonths: Int = 24,
    val startYear: Int = 2026,
    val startMonthOfYear: Int = 12,
    val plannedHires: List<PlannedHire> = defaultSeedHires()
)

fun defaultSeedHires(): List<PlannedHire> = listOf(
    PlannedHire(
        id = "hire_1",
        roleTitle = "Senior Backend Engineer",
        department = Department.ENGINEERING,
        startMonth = 2,
        annualSalary = 155_000.0,
        headcount = 1
    ),
    PlannedHire(
        id = "hire_2",
        roleTitle = "Founding Account Executive",
        department = Department.SALES,
        startMonth = 4,
        annualSalary = 130_000.0,
        headcount = 1
    ),
    PlannedHire(
        id = "hire_3",
        roleTitle = "Product Designer",
        department = Department.PRODUCT,
        startMonth = 7,
        annualSalary = 135_000.0,
        headcount = 1
    ),
    PlannedHire(
        id = "hire_4",
        roleTitle = "Full-Stack Engineer",
        department = Department.ENGINEERING,
        startMonth = 10,
        annualSalary = 145_000.0,
        headcount = 1
    )
)

data class MonthlyProjection(
    val monthIndex: Int,
    val calendarLabel: String,
    val shortLabel: String,
    val startingCash: Double,
    val endingCash: Double,
    val mrr: Double,
    val grossProfit: Double,
    val newAndExpansionMrr: Double,
    val churnedMrr: Double,
    val existingPayroll: Double,
    val plannedHiresCost: Double,
    val fixedOpEx: Double,
    val totalOpEx: Double,
    val netBurn: Double,
    val totalHeadcount: Int,
    val newHiresThisMonth: List<PlannedHire>
)

enum class HealthStatus {
    STRONG,
    HEALTHY,
    WATCH,
    CRITICAL
}

data class UnitEconomicsSummary(
    val currentArr: Double,
    val endingArr: Double,
    val netMonthlyGrowthPct: Double,
    val annualizedGrowthPct: Double,
    val ltv: Double,
    val ltvCacRatio: Double,
    val ltvCacStatus: HealthStatus,
    val cacPaybackMonths: Double,
    val paybackStatus: HealthStatus,
    val burnMultiple: Double?,
    val burnMultipleStatus: HealthStatus,
    val ruleOf40: Double,
    val ruleOf40Status: HealthStatus
)

data class RunwaySimulationResult(
    val projections: List<MonthlyProjection>,
    val runwayMonths: Double?,
    val isDefaultAlive: Boolean,
    val zeroCashMonth: Double?,
    val zeroCashDateLabel: String,
    val zeroCashExactDateLabel: String,
    val fundraiseTriggerLabel: String,
    val breakEvenMonth: Int?,
    val breakEvenMonthLabel: String,
    val currentNetBurn: Double,
    val currentGrossBurn: Double,
    val currentGrossProfit: Double,
    val dailyNetBurn: Double,
    val hourlyNetBurn: Double,
    val burnCoveragePct: Double,
    val peakMonthlyBurn: Double,
    val peakBurnMonthLabel: String,
    val unitEconomics: UnitEconomicsSummary
)

enum class ScenarioPreset(
    val title: String,
    val subtitle: String,
    val buildInputs: () -> StartupInputs
) {
    SEED_BASELINE(
        title = "Seed Baseline",
        subtitle = "$1.25M cash · Balanced hiring",
        buildInputs = { StartupInputs() }
    ),
    LEAN_DEFAULT_ALIVE(
        title = "Default Alive",
        subtitle = "Lean burn · Faster break-even",
        buildInputs = {
            StartupInputs(
                startingCash = 950_000.0,
                startingHeadcount = 3,
                currentMonthlyPayroll = 28_000.0,
                baseFixedOpEx = 9_500.0,
                startingMrr = 32_000.0,
                monthlyNewMrrGrowthPct = 12.5,
                monthlyChurnPct = 2.2,
                grossMarginPct = 85.0,
                arpa = 450.0,
                cac = 1_100.0,
                plannedHires = listOf(
                    PlannedHire(
                        id = "lean_1",
                        roleTitle = "Full-Stack Engineer",
                        department = Department.ENGINEERING,
                        startMonth = 5,
                        annualSalary = 135_000.0
                    ),
                    PlannedHire(
                        id = "lean_2",
                        roleTitle = "Growth Marketer",
                        department = Department.MARKETING,
                        startMonth = 10,
                        annualSalary = 115_000.0
                    )
                )
            )
        }
    ),
    HYPERGROWTH(
        title = "Series A Push",
        subtitle = "$2.8M cash · Aggressive GTM",
        buildInputs = {
            StartupInputs(
                startingCash = 2_800_000.0,
                startingHeadcount = 8,
                currentMonthlyPayroll = 82_000.0,
                baseFixedOpEx = 26_000.0,
                startingMrr = 58_000.0,
                monthlyNewMrrGrowthPct = 15.0,
                monthlyChurnPct = 3.2,
                grossMarginPct = 81.0,
                arpa = 650.0,
                cac = 2_600.0,
                plannedHires = listOf(
                    PlannedHire("hg_1", "Staff Infra Engineer", Department.ENGINEERING, 1, 185_000.0),
                    PlannedHire("hg_2", "Enterprise AE Team", Department.SALES, 2, 145_000.0, headcount = 2),
                    PlannedHire("hg_3", "Product Manager", Department.PRODUCT, 4, 155_000.0),
                    PlannedHire("hg_4", "Solutions Engineer", Department.SALES, 6, 140_000.0),
                    PlannedHire("hg_5", "Senior ML Engineer", Department.ENGINEERING, 8, 180_000.0),
                    PlannedHire("hg_6", "RevOps Lead", Department.OPERATIONS, 11, 130_000.0)
                )
            )
        }
    ),
    DOWNSIDE_STRESS(
        title = "Stress Test",
        subtitle = "Slow growth · Elevated churn",
        buildInputs = {
            StartupInputs(
                startingCash = 750_000.0,
                startingHeadcount = 5,
                currentMonthlyPayroll = 46_000.0,
                baseFixedOpEx = 16_000.0,
                startingMrr = 19_000.0,
                monthlyNewMrrGrowthPct = 6.5,
                monthlyChurnPct = 5.2,
                grossMarginPct = 76.0,
                arpa = 240.0,
                cac = 1_650.0,
                plannedHires = listOf(
                    PlannedHire("st_1", "Backend Engineer", Department.ENGINEERING, 3, 150_000.0),
                    PlannedHire("st_2", "Account Executive", Department.SALES, 6, 125_000.0)
                )
            )
        }
    )
}
