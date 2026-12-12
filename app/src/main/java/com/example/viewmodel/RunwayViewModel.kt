package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.model.Department
import com.example.model.PlannedHire
import com.example.model.RunwayCalculatorEngine
import com.example.model.RunwaySimulationResult
import com.example.model.ScenarioPreset
import com.example.model.StartupInputs
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

enum class AppDestination(val label: String) {
    COCKPIT("Cockpit"),
    MODEL("Model"),
    METRICS("Metrics")
}

data class RunwayUiState(
    val selectedTab: AppDestination = AppDestination.COCKPIT,
    val inputs: StartupInputs = StartupInputs(),
    val activePreset: ScenarioPreset? = ScenarioPreset.SEED_BASELINE,
    val simulation: RunwaySimulationResult = RunwayCalculatorEngine.simulate(StartupInputs()),
    val pinnedBaseline: RunwaySimulationResult? = null,
    val selectedMonthIndex: Int? = null,
    val showHireSheet: Boolean = false,
    val editingHire: PlannedHire? = null
)

class RunwayViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(RunwayUiState())
    val uiState: StateFlow<RunwayUiState> = _uiState.asStateFlow()

    fun selectTab(tab: AppDestination) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun selectMonth(index: Int?) {
        _uiState.update { it.copy(selectedMonthIndex = index) }
    }

    fun applyPreset(preset: ScenarioPreset) {
        val newInputs = preset.buildInputs()
        _uiState.update { state ->
            state.copy(
                inputs = newInputs,
                activePreset = preset,
                simulation = RunwayCalculatorEngine.simulate(newInputs),
                selectedMonthIndex = null
            )
        }
    }

    fun toggleBaselinePin() {
        _uiState.update { state ->
            if (state.pinnedBaseline == null) {
                state.copy(pinnedBaseline = state.simulation)
            } else {
                state.copy(pinnedBaseline = null)
            }
        }
    }

    fun updateStartingCash(cash: Double) = updateInputs {
        copy(startingCash = cash.coerceIn(0.0, 25_000_000.0))
    }

    fun updateStartingHeadcount(count: Int) = updateInputs {
        copy(startingHeadcount = count.coerceIn(1, 200))
    }

    fun updateCurrentPayroll(payroll: Double) = updateInputs {
        copy(currentMonthlyPayroll = payroll.coerceIn(0.0, 1_000_000.0))
    }

    fun updateBaseFixedOpEx(opEx: Double) = updateInputs {
        copy(baseFixedOpEx = opEx.coerceIn(0.0, 500_000.0))
    }

    fun updateBurdenMultiplier(multiplier: Double) = updateInputs {
        copy(payrollBurdenMultiplier = multiplier.coerceIn(1.0, 1.5))
    }

    fun updateStartingMrr(mrr: Double) = updateInputs {
        copy(startingMrr = mrr.coerceIn(0.0, 2_000_000.0))
    }

    fun updateMonthlyGrowthPct(pct: Double) = updateInputs {
        copy(monthlyNewMrrGrowthPct = pct.coerceIn(0.0, 40.0))
    }

    fun updateMonthlyChurnPct(pct: Double) = updateInputs {
        copy(monthlyChurnPct = pct.coerceIn(0.0, 25.0))
    }

    fun updateGrossMarginPct(pct: Double) = updateInputs {
        copy(grossMarginPct = pct.coerceIn(20.0, 98.0))
    }

    fun updateArpa(arpa: Double) = updateInputs {
        copy(arpa = arpa.coerceIn(10.0, 25_000.0))
    }

    fun updateCac(cac: Double) = updateInputs {
        copy(cac = cac.coerceIn(0.0, 50_000.0))
    }

    fun updateHorizonMonths(months: Int) = updateInputs {
        copy(horizonMonths = months.coerceIn(12, 36))
    }

    fun openAddHireSheet() {
        _uiState.update { it.copy(showHireSheet = true, editingHire = null) }
    }

    fun openEditHireSheet(hire: PlannedHire) {
        _uiState.update { it.copy(showHireSheet = true, editingHire = hire) }
    }

    fun dismissHireSheet() {
        _uiState.update { it.copy(showHireSheet = false, editingHire = null) }
    }

    fun quickAddRole(roleTitle: String, department: Department, annualSalary: Double) {
        val nextMonth = (_uiState.value.inputs.plannedHires.maxOfOrNull { it.startMonth } ?: 0) + 2
        val clampedMonth = nextMonth.coerceIn(1, _uiState.value.inputs.horizonMonths)
        val hire = PlannedHire(
            id = UUID.randomUUID().toString(),
            roleTitle = roleTitle,
            department = department,
            startMonth = clampedMonth,
            annualSalary = annualSalary,
            headcount = 1,
            isEnabled = true
        )
        updateInputs { copy(plannedHires = (plannedHires + hire).sortedBy { it.startMonth }) }
    }

    fun saveHire(
        roleTitle: String,
        department: Department,
        startMonth: Int,
        annualSalary: Double,
        headcount: Int
    ) {
        val cleanTitle = roleTitle.trim().ifEmpty { "${department.label} Hire" }
        val editing = _uiState.value.editingHire
        val updatedHire = PlannedHire(
            id = editing?.id ?: UUID.randomUUID().toString(),
            roleTitle = cleanTitle,
            department = department,
            startMonth = startMonth.coerceIn(1, _uiState.value.inputs.horizonMonths),
            annualSalary = annualSalary.coerceIn(20_000.0, 500_000.0),
            headcount = headcount.coerceIn(1, 20),
            isEnabled = editing?.isEnabled ?: true
        )
        _uiState.update { state ->
            val updatedList = if (editing != null) {
                state.inputs.plannedHires.map { if (it.id == editing.id) updatedHire else it }
            } else {
                state.inputs.plannedHires + updatedHire
            }.sortedBy { it.startMonth }

            val newInputs = state.inputs.copy(plannedHires = updatedList)
            state.copy(
                inputs = newInputs,
                activePreset = null,
                simulation = RunwayCalculatorEngine.simulate(newInputs),
                showHireSheet = false,
                editingHire = null
            )
        }
    }

    fun toggleHireEnabled(hireId: String) = updateInputs {
        copy(
            plannedHires = plannedHires.map {
                if (it.id == hireId) it.copy(isEnabled = !it.isEnabled) else it
            }
        )
    }

    fun shiftHireMonth(hireId: String, delta: Int) = updateInputs {
        copy(
            plannedHires = plannedHires.map {
                if (it.id == hireId) {
                    it.copy(startMonth = (it.startMonth + delta).coerceIn(1, horizonMonths))
                } else it
            }.sortedBy { it.startMonth }
        )
    }

    fun deleteHire(hireId: String) = updateInputs {
        copy(plannedHires = plannedHires.filterNot { it.id == hireId })
    }

    private inline fun updateInputs(transform: StartupInputs.() -> StartupInputs) {
        _uiState.update { state ->
            val newInputs = state.inputs.transform()
            val clampedSelected = state.selectedMonthIndex?.coerceIn(0, newInputs.horizonMonths)
            state.copy(
                inputs = newInputs,
                activePreset = null,
                simulation = RunwayCalculatorEngine.simulate(newInputs),
                selectedMonthIndex = clampedSelected
            )
        }
    }
}
