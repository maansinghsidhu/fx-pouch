package com.northfield.fxpouch.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.fxpouch.R
import com.northfield.fxpouch.domain.engine.FxLedgerEngine
import com.northfield.fxpouch.domain.model.CurrencyCatalog
import com.northfield.fxpouch.domain.model.CurrencyEnvelope
import com.northfield.fxpouch.domain.model.EnvelopeKind
import com.northfield.fxpouch.domain.model.ExpenseCategory
import com.northfield.fxpouch.ui.theme.FxNumericBodyStyle

private val HOME_CURRENCIES = listOf("USD", "EUR", "GBP", "CAD", "AUD")
private val LOCAL_CURRENCIES = listOf("JPY", "EUR", "GBP", "MXN", "THB", "KRW", "INR", "CHF", "TRY")

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
fun CreateTripSheet(
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        homeCurrency: String,
        localCurrency: String,
        budgetLocal: Double,
        kind: EnvelopeKind,
        durationDays: Int,
    ) -> Unit,
) {
    var tripName by rememberSaveable { mutableStateOf("Tokyo Autumn") }
    var homeCurrency by rememberSaveable { mutableStateOf("USD") }
    var localCurrency by rememberSaveable { mutableStateOf("JPY") }
    var budgetText by rememberSaveable { mutableStateOf("80000") }
    var daysText by rememberSaveable { mutableStateOf("7") }
    var kind by rememberSaveable { mutableStateOf(EnvelopeKind.CASH) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.sheet_create_trip_title),
                style = MaterialTheme.typography.titleLarge,
            )
            OutlinedTextField(
                value = tripName,
                onValueChange = { tripName = it },
                label = { Text(stringResource(R.string.label_trip_name)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_trip_name"),
            )
            Text(
                text = stringResource(R.string.label_home_currency),
                style = MaterialTheme.typography.labelLarge,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                HOME_CURRENCIES.forEach { code ->
                    FilterChip(
                        selected = homeCurrency == code,
                        onClick = { homeCurrency = code },
                        label = { Text(code) },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("chip_home_$code"),
                    )
                }
            }
            Text(
                text = stringResource(R.string.label_local_currency),
                style = MaterialTheme.typography.labelLarge,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                LOCAL_CURRENCIES.forEach { code ->
                    FilterChip(
                        selected = localCurrency == code,
                        onClick = { localCurrency = code },
                        label = { Text(code) },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("chip_local_$code"),
                    )
                }
            }
            Text(
                text = stringResource(R.string.label_envelope_kind),
                style = MaterialTheme.typography.labelLarge,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = kind == EnvelopeKind.CASH,
                    onClick = { kind = EnvelopeKind.CASH },
                    label = { Text(stringResource(R.string.kind_cash_label)) },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("chip_kind_cash"),
                )
                FilterChip(
                    selected = kind == EnvelopeKind.CARD,
                    onClick = { kind = EnvelopeKind.CARD },
                    label = { Text(stringResource(R.string.kind_card_label)) },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("chip_kind_card"),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = budgetText,
                    onValueChange = { budgetText = it },
                    label = { Text(stringResource(R.string.label_initial_local_budget, localCurrency)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    textStyle = FxNumericBodyStyle,
                    modifier = Modifier
                        .weight(1.4f)
                        .testTag("input_trip_budget"),
                )
                OutlinedTextField(
                    value = daysText,
                    onValueChange = { daysText = it },
                    label = { Text(stringResource(R.string.label_trip_days)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    textStyle = FxNumericBodyStyle,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_trip_days"),
                )
            }
            Button(
                onClick = {
                    val budget = budgetText.toDoubleOrNull() ?: 1000.0
                    val days = (daysText.toIntOrNull() ?: 7).coerceIn(1, 365)
                    onSave(tripName, homeCurrency, localCurrency, budget, kind, days)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("btn_save_trip"),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text(text = stringResource(R.string.action_save_trip))
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
fun CreateEnvelopeSheet(
    homeCurrency: String,
    onDismiss: () -> Unit,
    onSave: (
        label: String,
        currencyCode: String,
        kind: EnvelopeKind,
        amountLocal: Double,
        midRate: Double,
    ) -> Unit,
) {
    var currencyCode by rememberSaveable { mutableStateOf("EUR") }
    var kind by rememberSaveable { mutableStateOf(EnvelopeKind.CARD) }
    var label by rememberSaveable { mutableStateOf("Travel Card") }
    var amountText by rememberSaveable { mutableStateOf("1000") }
    var rateText by rememberSaveable {
        mutableStateOf("%.4f".format(CurrencyCatalog.estimateRate(homeCurrency, "EUR")))
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.sheet_create_envelope_title),
                style = MaterialTheme.typography.titleLarge,
            )
            OutlinedTextField(
                value = label,
                onValueChange = { label = it },
                label = { Text(stringResource(R.string.label_envelope_name)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_env_label"),
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                LOCAL_CURRENCIES.forEach { code ->
                    FilterChip(
                        selected = currencyCode == code,
                        onClick = {
                            currencyCode = code
                            rateText = "%.4f".format(CurrencyCatalog.estimateRate(homeCurrency, code))
                        },
                        label = { Text(code) },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = kind == EnvelopeKind.CASH,
                    onClick = { kind = EnvelopeKind.CASH },
                    label = { Text(stringResource(R.string.kind_cash_label)) },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                )
                FilterChip(
                    selected = kind == EnvelopeKind.CARD,
                    onClick = { kind = EnvelopeKind.CARD },
                    label = { Text(stringResource(R.string.kind_card_label)) },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text(stringResource(R.string.label_initial_local_budget, currencyCode)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    textStyle = FxNumericBodyStyle,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_env_amount"),
                )
                OutlinedTextField(
                    value = rateText,
                    onValueChange = { rateText = it },
                    label = { Text(stringResource(R.string.label_dcc_mid_rate)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    textStyle = FxNumericBodyStyle,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_env_rate"),
                )
            }
            Button(
                onClick = {
                    val amount = amountText.toDoubleOrNull() ?: 500.0
                    val rate = rateText.toDoubleOrNull() ?: CurrencyCatalog.estimateRate(homeCurrency, currencyCode)
                    onSave(label, currencyCode, kind, amount, rate)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("btn_save_envelope"),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text(text = stringResource(R.string.action_save_envelope))
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
fun QuickExpenseSheet(
    envelopes: List<CurrencyEnvelope>,
    initialEnvelopeId: String?,
    homeCurrency: String,
    prefillAmount: String,
    prefillMerchant: String,
    prefillCategory: ExpenseCategory,
    onDismiss: () -> Unit,
    onSave: (
        envelopeId: String,
        merchant: String,
        category: ExpenseCategory,
        localAmount: Double,
        note: String,
    ) -> Unit,
) {
    if (envelopes.isEmpty()) return
    var selectedEnvId by rememberSaveable { mutableStateOf(initialEnvelopeId ?: envelopes.first().id) }
    val selectedEnv = envelopes.firstOrNull { it.id == selectedEnvId } ?: envelopes.first()
    var merchant by rememberSaveable { mutableStateOf(prefillMerchant) }
    var amountText by rememberSaveable { mutableStateOf(prefillAmount) }
    var category by rememberSaveable { mutableStateOf(prefillCategory) }
    var note by rememberSaveable { mutableStateOf("") }

    val parsedLocal = amountText.toDoubleOrNull() ?: 0.0
    val homePreview = FxLedgerEngine.localToHome(parsedLocal, selectedEnv.effectiveLocalPerHome)
    val homeSym = CurrencyCatalog.symbolFor(homeCurrency)

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.sheet_quick_expense_title),
                style = MaterialTheme.typography.titleLarge,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                envelopes.forEach { env ->
                    FilterChip(
                        selected = env.id == selectedEnv.id,
                        onClick = { selectedEnvId = env.id },
                        label = { Text("${env.currencyCode} · ${env.label}") },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    )
                }
            }
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text(stringResource(R.string.label_expense_amount_local, selectedEnv.currencyCode)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                textStyle = FxNumericBodyStyle,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_expense_amount"),
            )
            Text(
                text = stringResource(
                    R.string.expense_home_preview,
                    "$homeSym${"%.2f".format(homePreview)} $homeCurrency",
                    "%.2f".format(selectedEnv.effectiveLocalPerHome),
                ),
                style = FxNumericBodyStyle,
                color = MaterialTheme.colorScheme.primary,
            )
            OutlinedTextField(
                value = merchant,
                onValueChange = { merchant = it },
                label = { Text(stringResource(R.string.label_expense_merchant)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_expense_merchant"),
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ExpenseCategory.entries.filter { it != ExpenseCategory.ATM_FEE }.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat.name) },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("chip_cat_${cat.name}"),
                    )
                }
            }
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(stringResource(R.string.label_expense_note)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_expense_note"),
            )
            Button(
                onClick = {
                    val amount = (amountText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.01)
                    onSave(selectedEnv.id, merchant, category, amount, note)
                },
                enabled = (amountText.toDoubleOrNull() ?: 0.0) > 0.0,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("btn_save_expense"),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text(text = stringResource(R.string.action_save_expense))
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
fun AtmExchangeSheet(
    envelopes: List<CurrencyEnvelope>,
    homeCurrency: String,
    onDismiss: () -> Unit,
    onSave: (
        sourceCardEnvelopeId: String?,
        targetCashEnvelopeId: String,
        withdrawnLocal: Double,
        bankRate: Double,
        flatFeeHome: Double,
        percentFee: Double,
    ) -> Unit,
) {
    val cashEnvelopes = envelopes.filter { it.kind == EnvelopeKind.CASH }.ifEmpty { envelopes }
    val cardEnvelopes = envelopes.filter { it.kind == EnvelopeKind.CARD }
    if (cashEnvelopes.isEmpty()) return

    var targetCashId by rememberSaveable { mutableStateOf(cashEnvelopes.first().id) }
    var sourceCardId by rememberSaveable { mutableStateOf<String?>(cardEnvelopes.firstOrNull()?.id) }
    val targetEnv = cashEnvelopes.firstOrNull { it.id == targetCashId } ?: cashEnvelopes.first()

    var withdrawnText by rememberSaveable { mutableStateOf("20000") }
    var bankRateText by rememberSaveable { mutableStateOf("%.2f".format(targetEnv.midMarketLocalPerHome)) }
    var flatFeeText by rememberSaveable { mutableStateOf("5.00") }
    var pctFeeText by rememberSaveable { mutableStateOf("2.0") }

    val (effectiveRate, totalHome) = FxLedgerEngine.computeAtmAmortizedRate(
        withdrawnLocal = withdrawnText.toDoubleOrNull() ?: 1.0,
        bankRateLocalPerHome = bankRateText.toDoubleOrNull() ?: targetEnv.midMarketLocalPerHome,
        atmFlatFeeHome = flatFeeText.toDoubleOrNull() ?: 0.0,
        atmPercentFee = pctFeeText.toDoubleOrNull() ?: 0.0,
    )

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.sheet_atm_title),
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = stringResource(R.string.label_atm_target_cash),
                style = MaterialTheme.typography.labelLarge,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                cashEnvelopes.forEach { env ->
                    FilterChip(
                        selected = env.id == targetEnv.id,
                        onClick = { targetCashId = env.id },
                        label = { Text("${env.currencyCode} · ${env.label}") },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = withdrawnText,
                    onValueChange = { withdrawnText = it },
                    label = { Text(stringResource(R.string.label_atm_withdrawn, targetEnv.currencyCode)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    textStyle = FxNumericBodyStyle,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_atm_withdrawn"),
                )
                OutlinedTextField(
                    value = bankRateText,
                    onValueChange = { bankRateText = it },
                    label = { Text(stringResource(R.string.label_atm_bank_rate)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    textStyle = FxNumericBodyStyle,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_atm_rate"),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = flatFeeText,
                    onValueChange = { flatFeeText = it },
                    label = { Text(stringResource(R.string.label_atm_flat_fee, homeCurrency)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    textStyle = FxNumericBodyStyle,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_atm_flat_fee"),
                )
                OutlinedTextField(
                    value = pctFeeText,
                    onValueChange = { pctFeeText = it },
                    label = { Text(stringResource(R.string.label_atm_pct_fee)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    textStyle = FxNumericBodyStyle,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_atm_pct_fee"),
                )
            }
            Text(
                text = stringResource(
                    R.string.atm_amortized_preview,
                    "1 $homeCurrency = ${"%.4f".format(effectiveRate)} ${targetEnv.currencyCode}",
                    "${"%.2f".format(totalHome)} $homeCurrency",
                ),
                style = FxNumericBodyStyle,
                color = MaterialTheme.colorScheme.primary,
            )
            Button(
                onClick = {
                    val withdrawn = (withdrawnText.toDoubleOrNull() ?: 0.0).coerceAtLeast(1.0)
                    val rate = (bankRateText.toDoubleOrNull() ?: targetEnv.midMarketLocalPerHome)
                        .coerceAtLeast(0.0001)
                    val flat = (flatFeeText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
                    val pct = (pctFeeText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
                    onSave(sourceCardId, targetEnv.id, withdrawn, rate, flat, pct)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("btn_save_atm"),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text(text = stringResource(R.string.action_apply_atm_swap))
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun RateOverrideSheet(
    envelope: CurrencyEnvelope,
    homeCurrency: String,
    onDismiss: () -> Unit,
    onSave: (midMarketRate: Double, customBoothRate: Double?) -> Unit,
) {
    var midText by rememberSaveable { mutableStateOf("%.4f".format(envelope.midMarketLocalPerHome)) }
    var boothText by rememberSaveable {
        mutableStateOf(envelope.customRateOverride?.let { "%.4f".format(it) }.orEmpty())
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.sheet_rate_override_title, envelope.currencyCode),
                style = MaterialTheme.typography.titleLarge,
            )
            OutlinedTextField(
                value = midText,
                onValueChange = { midText = it },
                label = { Text(stringResource(R.string.label_mid_market_pair, homeCurrency, envelope.currencyCode)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                textStyle = FxNumericBodyStyle,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_override_mid_rate"),
            )
            OutlinedTextField(
                value = boothText,
                onValueChange = { boothText = it },
                label = { Text(stringResource(R.string.label_custom_booth_override)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                textStyle = FxNumericBodyStyle,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_override_booth_rate"),
            )
            Button(
                onClick = {
                    val mid = (midText.toDoubleOrNull() ?: envelope.midMarketLocalPerHome).coerceAtLeast(0.0001)
                    val booth = boothText.toDoubleOrNull()?.takeIf { it > 0.0 }
                    onSave(mid, booth)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("btn_save_rate_override"),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text(text = stringResource(R.string.action_save_rates))
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}
