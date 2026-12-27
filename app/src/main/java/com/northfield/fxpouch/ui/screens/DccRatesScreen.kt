package com.northfield.fxpouch.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CurrencyExchange
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.fxpouch.R
import com.northfield.fxpouch.ui.components.DccMarkupDialCanvas
import com.northfield.fxpouch.ui.state.FxPouchUiState
import com.northfield.fxpouch.ui.theme.FxNumericBodyStyle

@Composable
fun DccRatesScreen(
    uiState: FxPouchUiState,
    onUpdateDccInputs: (
        localBillText: String?,
        midMarketRateText: String?,
        dccOfferedHomeText: String?,
        cardFxFeeText: String?,
    ) -> Unit,
    onLoadAirportPreset: () -> Unit,
    onOpenAtmSwap: () -> Unit,
    onOpenRateOverride: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val homeCurrency = uiState.activeTrip?.homeCurrency ?: "USD"
    val localCurrency = uiState.selectedEnvelope?.currencyCode ?: "JPY"

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.dcc_screen_title),
                    style = MaterialTheme.typography.titleLarge,
                )
                FilledTonalButton(
                    onClick = onLoadAirportPreset,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("btn_dcc_sample_trap"),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WarningAmber,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.size(6.dp))
                    Text(text = stringResource(R.string.action_dcc_sample_trap))
                }
            }
        }

        item {
            DccMarkupDialCanvas(
                evaluation = uiState.dccEvaluation,
                homeCurrency = homeCurrency,
                localCurrency = localCurrency,
            )
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = stringResource(R.string.dcc_inputs_title),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedTextField(
                            value = uiState.dccInputs.localBillText,
                            onValueChange = { onUpdateDccInputs(it, null, null, null) },
                            label = { Text(stringResource(R.string.label_dcc_local_bill, localCurrency)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            textStyle = FxNumericBodyStyle,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_dcc_local_bill"),
                        )
                        OutlinedTextField(
                            value = uiState.dccInputs.midMarketRateText,
                            onValueChange = { onUpdateDccInputs(null, it, null, null) },
                            label = { Text(stringResource(R.string.label_dcc_mid_rate)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            textStyle = FxNumericBodyStyle,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_dcc_mid_rate"),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedTextField(
                            value = uiState.dccInputs.dccOfferedHomeText,
                            onValueChange = { onUpdateDccInputs(null, null, it, null) },
                            label = { Text(stringResource(R.string.label_dcc_offered_home, homeCurrency)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            textStyle = FxNumericBodyStyle,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_dcc_offered_home"),
                        )
                        OutlinedTextField(
                            value = uiState.dccInputs.cardFxFeeText,
                            onValueChange = { onUpdateDccInputs(null, null, null, it) },
                            label = { Text(stringResource(R.string.label_dcc_card_fee_pct)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            textStyle = FxNumericBodyStyle,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_dcc_card_fee"),
                        )
                    }
                }
            }
        }

        if (uiState.activeTrip != null && uiState.selectedEnvelope != null) {
            val env = uiState.selectedEnvelope
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.rates_envelope_card_title, env.label),
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = stringResource(
                                R.string.rates_envelope_detail,
                                "1 $homeCurrency = ${"%.4f".format(env.midMarketLocalPerHome)} ${env.currencyCode}",
                                "1 $homeCurrency = ${"%.4f".format(env.effectiveLocalPerHome)} ${env.currencyCode}",
                            ),
                            style = FxNumericBodyStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            FilledTonalButton(
                                onClick = onOpenRateOverride,
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("btn_open_rate_override"),
                            ) {
                                Text(text = stringResource(R.string.action_override_booth_rate))
                            }
                            FilledTonalButton(
                                onClick = onOpenAtmSwap,
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("btn_open_atm_from_rates"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CurrencyExchange,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.size(6.dp))
                                Text(text = stringResource(R.string.action_atm_fee_calc))
                            }
                        }
                    }
                }
            }
        }
    }
}
