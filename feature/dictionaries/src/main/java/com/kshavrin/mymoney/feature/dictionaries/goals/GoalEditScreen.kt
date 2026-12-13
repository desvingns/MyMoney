package com.kshavrin.mymoney.feature.dictionaries.goals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.kshavrin.mymoney.core.designsystem.form.FormBottomBar
import com.kshavrin.mymoney.core.designsystem.icon.goalIcon
import com.kshavrin.mymoney.core.designsystem.insets.SafeAreaInsets
import com.kshavrin.mymoney.core.domain.model.GoalStatus
import com.kshavrin.mymoney.core.domain.model.GoalVariant
import com.kshavrin.mymoney.core.ui.theme.goalBreakdownRowLabel
import com.kshavrin.mymoney.core.ui.theme.goalBreakdownSectionContainer
import com.kshavrin.mymoney.core.ui.theme.goalBreakdownSectionHeader
import com.kshavrin.mymoney.core.ui.theme.goalBreakdownSectionOutline
import com.kshavrin.mymoney.core.ui.theme.goalCreditProjectionAmount
import com.kshavrin.mymoney.core.ui.theme.goalCreditProjectionContainer
import com.kshavrin.mymoney.core.ui.theme.goalCreditProjectionContent
import com.kshavrin.mymoney.core.ui.theme.goalCreditProjectionLabel
import com.kshavrin.mymoney.core.ui.theme.goalCreditUnderfundedContainer
import com.kshavrin.mymoney.core.ui.theme.goalCreditUnderfundedContent
import com.kshavrin.mymoney.core.ui.theme.goalFormReadOnlyContainer
import com.kshavrin.mymoney.feature.dictionaries.R
import com.kshavrin.mymoney.feature.dictionaries.common.GOAL_ICON_KEYS
import com.kshavrin.mymoney.feature.dictionaries.common.IconPickerSheet
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun GoalEditRoute(
    onBack: () -> Unit,
    viewModel: GoalEditViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(viewModel) {
        viewModel.actions.collect { action ->
            when (action) {
                GoalEditAction.NavigateBack -> onBack()
            }
        }
    }
    GoalEditContent(state = state, onEvent = viewModel::onEvent)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalEditContent(
    state: GoalEditState,
    onEvent: (GoalEditEvent) -> Unit,
) {
    var iconPickerVisible by remember { mutableStateOf(false) }
    var accountMenuOpen by remember { mutableStateOf(false) }

    Scaffold(
        contentWindowInsets = SafeAreaInsets.screen,
        topBar = {
            TopAppBar(
                windowInsets = SafeAreaInsets.topBar,
                title = { Text(stringResource(R.string.goals_title)) },
                navigationIcon = {
                    IconButton(onClick = { onEvent(GoalEditEvent.BackClicked) }) {
                        Icon(
                            Icons.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.dictionaries_back),
                        )
                    }
                },
            )
        },
        bottomBar = {
            FormBottomBar(
                text = stringResource(R.string.goal_save),
                enabled = state.canSave,
                onSave = { onEvent(GoalEditEvent.SaveClicked) },
            )
        },
    ) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = state.name,
                onValueChange = { onEvent(GoalEditEvent.NameChanged(it)) },
                label = { Text(stringResource(R.string.goal_name)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Text(
                text = stringResource(R.string.goal_icon),
                style = MaterialTheme.typography.titleSmall,
            )
            val iconDescription = stringResource(R.string.goal_choose_icon)
            Box(
                modifier =
                    Modifier
                        .size(56.dp)
                        .semantics { contentDescription = iconDescription }
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { iconPickerVisible = true },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = goalIcon(state.iconKey),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(28.dp),
                )
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = state.variant == GoalVariant.SAVINGS,
                    onClick = { onEvent(GoalEditEvent.VariantChanged(GoalVariant.SAVINGS)) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                ) {
                    Text(stringResource(R.string.goal_variant_savings))
                }
                SegmentedButton(
                    selected = state.variant == GoalVariant.CREDIT,
                    onClick = { onEvent(GoalEditEvent.VariantChanged(GoalVariant.CREDIT)) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                ) {
                    Text(stringResource(R.string.goal_variant_credit))
                }
            }

            val selectedAccount = state.accounts.firstOrNull { it.id == state.accountId }
            ExposedDropdownMenuBox(
                expanded = accountMenuOpen,
                onExpandedChange = { accountMenuOpen = it },
            ) {
                OutlinedTextField(
                    value = selectedAccount?.name.orEmpty(),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(R.string.goal_account)) },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = accountMenuOpen)
                    },
                    modifier =
                        Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                )
                ExposedDropdownMenu(
                    expanded = accountMenuOpen,
                    onDismissRequest = { accountMenuOpen = false },
                ) {
                    state.accounts.forEach { account ->
                        DropdownMenuItem(
                            text = { Text(account.name) },
                            onClick = {
                                onEvent(GoalEditEvent.AccountSelected(account.id))
                                accountMenuOpen = false
                            },
                        )
                    }
                }
            }

            Text(text = stringResource(R.string.goal_current_balance, state.currentBalanceFormatted))

            val amountError = state.errorMessage == "amount_format"

            OutlinedTextField(
                value = state.startingCapital,
                onValueChange = { onEvent(GoalEditEvent.StartingCapitalChanged(it)) },
                label = { Text(stringResource(R.string.goal_starting_capital)) },
                singleLine = true,
                isError = amountError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
            )

            state.capitalDelta?.let { delta ->
                val amount = state.capitalDeltaAmountFormatted.orEmpty()
                val text =
                    when {
                        delta.signum() > 0 -> stringResource(R.string.goal_remaining_on_account, amount)
                        delta.signum() < 0 -> stringResource(R.string.goal_short_on_account, amount)
                        else -> stringResource(R.string.goal_capital_exact)
                    }
                Text(text = text, style = MaterialTheme.typography.bodySmall)
            }

            OutlinedTextField(
                value = state.monthlyContribution,
                onValueChange = { onEvent(GoalEditEvent.MonthlyChanged(it)) },
                label = { Text(stringResource(R.string.goal_monthly_contribution)) },
                singleLine = true,
                readOnly = state.advancedContribution,
                isError = amountError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Checkbox(
                    checked = state.advancedContribution,
                    onCheckedChange = { onEvent(GoalEditEvent.AdvancedToggled(it)) },
                )
                Text(stringResource(R.string.goal_advanced_contribution))
            }

            if (state.advancedContribution) {
                BreakdownSection(
                    header = stringResource(R.string.goal_monthly_income),
                    rows = state.incomeRows,
                    addLabel = stringResource(R.string.goal_contribution_add_income),
                    onAdd = { onEvent(GoalEditEvent.IncomeAdded) },
                    onRemove = { onEvent(GoalEditEvent.IncomeRemoved(it)) },
                    onNameChange = { index, value ->
                        onEvent(GoalEditEvent.IncomeNameChanged(index, value))
                    },
                    onAmountChange = { index, value ->
                        onEvent(GoalEditEvent.IncomeAmountChanged(index, value))
                    },
                )
                BreakdownSection(
                    header = stringResource(R.string.goal_monthly_expense),
                    rows = state.expenseRows,
                    addLabel = stringResource(R.string.goal_contribution_add_expense),
                    onAdd = { onEvent(GoalEditEvent.ExpenseAdded) },
                    onRemove = { onEvent(GoalEditEvent.ExpenseRemoved(it)) },
                    onNameChange = { index, value ->
                        onEvent(GoalEditEvent.ExpenseNameChanged(index, value))
                    },
                    onAmountChange = { index, value ->
                        onEvent(GoalEditEvent.ExpenseAmountChanged(index, value))
                    },
                )
            }

            OutlinedTextField(
                value = state.targetAmount,
                onValueChange = { onEvent(GoalEditEvent.TargetChanged(it)) },
                label = { Text(stringResource(R.string.goal_target_amount)) },
                singleLine = true,
                isError = amountError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
            )

            if (amountError) {
                Text(
                    text = stringResource(R.string.goal_error_amount_format),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            state.savingsProjection?.let { projection ->
                val text =
                    when (projection.status) {
                        GoalStatus.ALREADY_ACHIEVED -> stringResource(R.string.goal_already_achieved)
                        GoalStatus.UNREACHABLE -> stringResource(R.string.goal_unreachable)
                        GoalStatus.ON_TRACK -> {
                            val date = projection.achievementDate?.format(GOAL_DATE_FORMATTER).orEmpty()
                            stringResource(R.string.goal_achievement_date, date)
                        }
                    }
                Text(text = text)
            }

            if (state.variant == GoalVariant.CREDIT) {
                CreditFields(state = state, onEvent = onEvent)
            }
        }
    }

    if (iconPickerVisible) {
        IconPickerSheet(
            iconKeys = GOAL_ICON_KEYS,
            selectedIconKey = state.iconKey,
            iconFor = { goalIcon(it) },
            onIconSelected = {
                onEvent(GoalEditEvent.IconSelected(it))
                iconPickerVisible = false
            },
            onDismiss = { iconPickerVisible = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreditFields(
    state: GoalEditState,
    onEvent: (GoalEditEvent) -> Unit,
) {
    val amountError = state.errorMessage == "amount_format"

    OutlinedTextField(
        value = state.annualRatePercent,
        onValueChange = { onEvent(GoalEditEvent.RateChanged(it)) },
        label = { Text(stringResource(R.string.goal_interest_rate)) },
        singleLine = true,
        isError = amountError,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.fillMaxWidth(),
    )

    OutlinedTextField(
        value = state.downPayment,
        onValueChange = { onEvent(GoalEditEvent.DownPaymentChanged(it)) },
        label = { Text(stringResource(R.string.goal_down_payment)) },
        singleLine = true,
        isError = amountError,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.fillMaxWidth(),
    )

    OutlinedTextField(
        value = state.termYears,
        onValueChange = { onEvent(GoalEditEvent.TermYearsChanged(it)) },
        label = { Text(stringResource(R.string.goal_loan_term_years)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth(),
    )

    state.loanProjection?.let { projection ->
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.goalFormReadOnlyContainer,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(R.string.goal_monthly_payment),
                    style = MaterialTheme.typography.goalCreditProjectionLabel,
                )
                Text(
                    text = state.loanProjectionMonthlyPaymentFormatted.orEmpty(),
                    style = MaterialTheme.typography.goalCreditProjectionAmount,
                )
                Text(
                    text =
                        stringResource(
                            R.string.goal_years_to_down_payment,
                            monthsToYearsLabel(state.loanProjectionAccumulationMonths),
                        ),
                    style = MaterialTheme.typography.goalCreditProjectionLabel,
                )
                Text(
                    text =
                        stringResource(
                            R.string.goal_total_years_to_payoff,
                            monthsToYearsLabel(state.loanProjectionTotalMonths),
                        ),
                    style = MaterialTheme.typography.goalCreditProjectionLabel,
                )
            }
        }

        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.goalCreditProjectionContainer,
            contentColor = MaterialTheme.colorScheme.goalCreditProjectionContent,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text =
                        stringResource(
                            R.string.goal_total_interest,
                            state.loanProjectionTotalInterestFormatted.orEmpty(),
                        ),
                    style = MaterialTheme.typography.goalCreditProjectionLabel,
                )
                Text(
                    text =
                        stringResource(
                            R.string.goal_total_paid,
                            state.loanProjectionTotalPaidFormatted.orEmpty(),
                        ),
                    style = MaterialTheme.typography.goalCreditProjectionLabel,
                )
            }
        }

        if (projection.underfunded) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.goalCreditUnderfundedContainer,
                contentColor = MaterialTheme.colorScheme.goalCreditUnderfundedContent,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = stringResource(R.string.goal_underfunded),
                    style = MaterialTheme.typography.goalCreditProjectionLabel,
                    modifier = Modifier.padding(16.dp),
                )
            }
        }
    }
}

@Composable
private fun monthsToYearsLabel(months: Int?): String =
    if (months == null) {
        stringResource(R.string.goal_accumulation_unreachable)
    } else {
        stringResource(R.string.goal_years_months, months / 12, months % 12)
    }

@Composable
private fun BreakdownSection(
    header: String,
    rows: List<ContributionRowUi>,
    addLabel: String,
    onAdd: () -> Unit,
    onRemove: (Int) -> Unit,
    onNameChange: (Int, String) -> Unit,
    onAmountChange: (Int, String) -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.goalBreakdownSectionContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.goalBreakdownSectionOutline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = header,
                style = MaterialTheme.typography.goalBreakdownSectionHeader,
            )
            rows.forEachIndexed { index, row ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    OutlinedTextField(
                        value = row.name,
                        onValueChange = { onNameChange(index, it) },
                        label = {
                            Text(
                                text = stringResource(R.string.goal_contribution_row_name),
                                style = MaterialTheme.typography.goalBreakdownRowLabel,
                            )
                        },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = row.amount,
                        onValueChange = { onAmountChange(index, it) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = { onRemove(index) }) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = stringResource(R.string.goal_contribution_remove),
                        )
                    }
                }
            }
            TextButton(onClick = onAdd) {
                Text(addLabel)
            }
        }
    }
}

private val GOAL_DATE_FORMATTER: DateTimeFormatter =
    DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
