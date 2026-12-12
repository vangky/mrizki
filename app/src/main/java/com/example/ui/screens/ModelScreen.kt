package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.Department
import com.example.model.PlannedHire
import com.example.model.RunwayFormatters
import com.example.ui.components.ParameterSliderCard
import com.example.ui.theme.LocalRunwayColors
import com.example.ui.theme.MonoMetricMedium
import com.example.ui.theme.MonoMetricSmall
import com.example.viewmodel.RunwayUiState
import com.example.viewmodel.RunwayViewModel

@Composable
fun ModelScreen(
    uiState: RunwayUiState,
    viewModel: RunwayViewModel,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val runwayColors = LocalRunwayColors.current
    val inputs = uiState.inputs

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("model_screen"),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 84.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Section 1: Treasury & Fixed Overhead
        item {
            Column(
                modifier = Modifier.widthIn(max = 760.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(
                    title = "Treasury & Base Cost Structure",
                    subtitle = "Cash on hand, existing team payroll, and fixed monthly overhead"
                )

                ParameterSliderCard(
                    label = "Starting Cash Balance",
                    formattedValue = RunwayFormatters.formatWholeCurrency(inputs.startingCash),
                    value = inputs.startingCash.toFloat(),
                    valueRange = 50_000f..5_000_000f,
                    onValueChange = { viewModel.updateStartingCash(it.toDouble()) },
                    accentColor = runwayColors.cashLine,
                    testTagPrefix = "model_cash",
                    rawEditableValue = inputs.startingCash.toLong().toString(),
                    onDirectValueCommit = { viewModel.updateStartingCash(it) }
                )

                ParameterSliderCard(
                    label = "Existing Monthly Payroll",
                    subtitle = "${inputs.startingHeadcount} current team members",
                    formattedValue = RunwayFormatters.formatWholeCurrency(inputs.currentMonthlyPayroll),
                    value = inputs.currentMonthlyPayroll.toFloat(),
                    valueRange = 0f..250_000f,
                    onValueChange = { viewModel.updateCurrentPayroll(it.toDouble()) },
                    accentColor = runwayColors.burn,
                    testTagPrefix = "model_payroll",
                    rawEditableValue = inputs.currentMonthlyPayroll.toLong().toString(),
                    onDirectValueCommit = { viewModel.updateCurrentPayroll(it) }
                )

                ParameterSliderCard(
                    label = "Base Fixed OpEx",
                    subtitle = "Cloud infra, tools, office, legal & G&A",
                    formattedValue = RunwayFormatters.formatWholeCurrency(inputs.baseFixedOpEx),
                    value = inputs.baseFixedOpEx.toFloat(),
                    valueRange = 0f..100_000f,
                    onValueChange = { viewModel.updateBaseFixedOpEx(it.toDouble()) },
                    accentColor = runwayColors.watch,
                    testTagPrefix = "model_opex",
                    rawEditableValue = inputs.baseFixedOpEx.toLong().toString(),
                    onDirectValueCommit = { viewModel.updateBaseFixedOpEx(it) }
                )

                ParameterSliderCard(
                    label = "Benefits & Tax Burden Multiplier",
                    subtitle = "Loaded cost factor applied to planned salaries",
                    formattedValue = String.format(java.util.Locale.US, "%.2fx", inputs.payrollBurdenMultiplier),
                    value = inputs.payrollBurdenMultiplier.toFloat(),
                    valueRange = 1.0f..1.45f,
                    onValueChange = { viewModel.updateBurdenMultiplier(it.toDouble()) },
                    accentColor = MaterialTheme.colorScheme.primary,
                    testTagPrefix = "model_burden"
                )
            }
        }

        // Section 2: SaaS Revenue & Unit Economics
        item {
            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .padding(top = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(
                    title = "SaaS Revenue & Unit Economics",
                    subtitle = "Compounding MRR growth, churn, margin, ARPA, and acquisition cost"
                )

                ParameterSliderCard(
                    label = "Starting MRR",
                    subtitle = "ARR: ${RunwayFormatters.formatCompactCurrency(inputs.startingMrr * 12.0)}",
                    formattedValue = RunwayFormatters.formatWholeCurrency(inputs.startingMrr),
                    value = inputs.startingMrr.toFloat(),
                    valueRange = 0f..350_000f,
                    onValueChange = { viewModel.updateStartingMrr(it.toDouble()) },
                    accentColor = runwayColors.growth,
                    testTagPrefix = "model_mrr",
                    rawEditableValue = inputs.startingMrr.toLong().toString(),
                    onDirectValueCommit = { viewModel.updateStartingMrr(it) }
                )

                ParameterSliderCard(
                    label = "Monthly New MRR Growth",
                    formattedValue = RunwayFormatters.formatPercent(inputs.monthlyNewMrrGrowthPct),
                    value = inputs.monthlyNewMrrGrowthPct.toFloat(),
                    valueRange = 0f..30f,
                    onValueChange = { viewModel.updateMonthlyGrowthPct(it.toDouble()) },
                    accentColor = runwayColors.growth,
                    testTagPrefix = "model_growth"
                )

                ParameterSliderCard(
                    label = "Monthly Churn Rate",
                    formattedValue = RunwayFormatters.formatPercent(inputs.monthlyChurnPct),
                    value = inputs.monthlyChurnPct.toFloat(),
                    valueRange = 0f..15f,
                    onValueChange = { viewModel.updateMonthlyChurnPct(it.toDouble()) },
                    accentColor = runwayColors.burn,
                    testTagPrefix = "model_churn"
                )

                ParameterSliderCard(
                    label = "Gross Margin",
                    subtitle = "Revenue remaining after hosting & support COGS",
                    formattedValue = RunwayFormatters.formatPercent(inputs.grossMarginPct, decimals = 0),
                    value = inputs.grossMarginPct.toFloat(),
                    valueRange = 40f..95f,
                    onValueChange = { viewModel.updateGrossMarginPct(it.toDouble()) },
                    accentColor = MaterialTheme.colorScheme.primary,
                    testTagPrefix = "model_margin"
                )

                ParameterSliderCard(
                    label = "ARPA (Monthly / Customer)",
                    formattedValue = RunwayFormatters.formatWholeCurrency(inputs.arpa),
                    value = inputs.arpa.toFloat(),
                    valueRange = 50f..3_000f,
                    onValueChange = { viewModel.updateArpa(it.toDouble()) },
                    accentColor = runwayColors.cashLine,
                    testTagPrefix = "model_arpa",
                    rawEditableValue = inputs.arpa.toLong().toString(),
                    onDirectValueCommit = { viewModel.updateArpa(it) }
                )

                ParameterSliderCard(
                    label = "Customer Acquisition Cost (CAC)",
                    formattedValue = RunwayFormatters.formatWholeCurrency(inputs.cac),
                    value = inputs.cac.toFloat(),
                    valueRange = 100f..10_000f,
                    onValueChange = { viewModel.updateCac(it.toDouble()) },
                    accentColor = runwayColors.watch,
                    testTagPrefix = "model_cac",
                    rawEditableValue = inputs.cac.toLong().toString(),
                    onDirectValueCommit = { viewModel.updateCac(it) }
                )
            }
        }

        // Section 3: Planned Hires by Month
        item {
            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .padding(top = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Planned Hires by Month",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        val activeCount = inputs.plannedHires.count { it.isEnabled }
                        Text(
                            text = "$activeCount active roles modeled across ${inputs.horizonMonths}M",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = { viewModel.openAddHireSheet() },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("add_hire_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PersonAdd,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Hire")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Quick-add role templates
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AssistChip(
                        onClick = {
                            viewModel.quickAddRole("Software Engineer", Department.ENGINEERING, 150_000.0)
                        },
                        label = { Text("+ Engineer") },
                        leadingIcon = { Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.testTag("quick_add_engineer")
                    )
                    AssistChip(
                        onClick = {
                            viewModel.quickAddRole("Account Executive", Department.SALES, 130_000.0)
                        },
                        label = { Text("+ Sales AE") },
                        leadingIcon = { Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.testTag("quick_add_ae")
                    )
                    AssistChip(
                        onClick = {
                            viewModel.quickAddRole("Product Designer", Department.PRODUCT, 135_000.0)
                        },
                        label = { Text("+ Designer") },
                        leadingIcon = { Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.testTag("quick_add_designer")
                    )
                }
            }
        }

        if (inputs.plannedHires.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxWidth()
                        .testTag("empty_hires_state"),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, runwayColors.hairline)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_empty_hires_1797111106777),
                            contentDescription = "Empty hiring plan illustration",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = stringResource(R.string.empty_hires_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.empty_hires_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(inputs.plannedHires, key = { it.id }) { hire ->
                PlannedHireCard(
                    hire = hire,
                    burdenMultiplier = inputs.payrollBurdenMultiplier,
                    maxMonth = inputs.horizonMonths,
                    onToggle = { viewModel.toggleHireEnabled(hire.id) },
                    onShiftMonth = { delta -> viewModel.shiftHireMonth(hire.id, delta) },
                    onEdit = { viewModel.openEditHireSheet(hire) },
                    onDelete = { viewModel.deleteHire(hire.id) },
                    modifier = Modifier.widthIn(max = 760.dp)
                )
            }
        }
    }

    if (uiState.showHireSheet) {
        HireEditorBottomSheet(
            editingHire = uiState.editingHire,
            horizonMonths = inputs.horizonMonths,
            onDismiss = { viewModel.dismissHireSheet() },
            onSave = { title, dept, startMonth, salary, headcount ->
                viewModel.saveHire(title, dept, startMonth, salary, headcount)
            }
        )
    }
}

@Composable
private fun SectionHeader(title: String, subtitle: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PlannedHireCard(
    hire: PlannedHire,
    burdenMultiplier: Double,
    maxMonth: Int,
    onToggle: () -> Unit,
    onShiftMonth: (Int) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val runwayColors = LocalRunwayColors.current
    val loadedMonthly = hire.monthlyLoadedCost(burdenMultiplier)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("hire_card_${hire.id}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (hire.isEnabled) runwayColors.hairline else runwayColors.hairline.copy(alpha = 0.5f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = hire.department.shortCode,
                            style = MonoMetricSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (hire.headcount > 1) "${hire.headcount}x ${hire.roleTitle}" else hire.roleTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (hire.isEnabled) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                        Text(
                            text = "${RunwayFormatters.formatCompactCurrency(hire.annualSalary)}/yr base · +${
                                RunwayFormatters.formatCompactCurrency(loadedMonthly)
                            }/mo loaded",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Switch(
                    checked = hire.isEnabled,
                    onCheckedChange = { onToggle() },
                    modifier = Modifier.testTag("hire_toggle_${hire.id}")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Quick Start Month stepper
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Starts",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FilledTonalIconButton(
                        onClick = { onShiftMonth(-1) },
                        enabled = hire.startMonth > 1,
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("hire_month_dec_${hire.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowLeft,
                            contentDescription = "Move hire earlier"
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = runwayColors.subtleSurface
                    ) {
                        Text(
                            text = "Month ${hire.startMonth}",
                            style = MonoMetricSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    FilledTonalIconButton(
                        onClick = { onShiftMonth(1) },
                        enabled = hire.startMonth < maxMonth,
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("hire_month_inc_${hire.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowRight,
                            contentDescription = "Delay hire by one month"
                        )
                    }
                }

                Row {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("hire_edit_${hire.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit planned hire",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("hire_delete_${hire.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete planned hire",
                            tint = runwayColors.burn,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HireEditorBottomSheet(
    editingHire: PlannedHire?,
    horizonMonths: Int,
    onDismiss: () -> Unit,
    onSave: (String, Department, Int, Double, Int) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var roleTitle by remember(editingHire) { mutableStateOf(editingHire?.roleTitle ?: "") }
    var department by remember(editingHire) { mutableStateOf(editingHire?.department ?: Department.ENGINEERING) }
    var startMonth by remember(editingHire) {
        mutableFloatStateOf((editingHire?.startMonth ?: 3).coerceIn(1, horizonMonths).toFloat())
    }
    var salaryText by remember(editingHire) {
        mutableStateOf((editingHire?.annualSalary?.toLong() ?: 145_000L).toString())
    }
    var headcount by remember(editingHire) { mutableIntStateOf(editingHire?.headcount ?: 1) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (editingHire == null) "Add Planned Hire" else "Edit Planned Hire",
                style = MaterialTheme.typography.headlineSmall
            )

            OutlinedTextField(
                value = roleTitle,
                onValueChange = { roleTitle = it },
                label = { Text("Role Title") },
                placeholder = { Text("e.g. Senior Backend Engineer") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hire_title_input")
            )

            Text("Department", style = MaterialTheme.typography.titleSmall)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Department.entries.forEach { dept ->
                    FilterChip(
                        selected = department == dept,
                        onClick = { department = dept },
                        label = { Text(dept.label) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = salaryText,
                    onValueChange = { salaryText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Annual Salary ($)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hire_salary_input")
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Headcount", style = MaterialTheme.typography.labelMedium)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(
                            onClick = { if (headcount > 1) headcount-- },
                            enabled = headcount > 1
                        ) { Text("-") }
                        Text(
                            text = "${headcount}x",
                            style = MonoMetricMedium
                        )
                        TextButton(
                            onClick = { if (headcount < 15) headcount++ }
                        ) { Text("+") }
                    }
                }
            }

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Start Month", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "Month ${startMonth.toInt()}",
                        style = MonoMetricMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = startMonth,
                    onValueChange = { startMonth = it },
                    valueRange = 1f..horizonMonths.toFloat()
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        val salary = salaryText.toDoubleOrNull() ?: 140_000.0
                        onSave(roleTitle, department, startMonth.toInt(), salary, headcount)
                    },
                    modifier = Modifier.testTag("save_hire_button")
                ) {
                    Text(if (editingHire == null) "Add to Plan" else "Save Changes")
                }
            }
        }
    }
}
