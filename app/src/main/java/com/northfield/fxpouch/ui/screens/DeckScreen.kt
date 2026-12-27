package com.northfield.fxpouch.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FlightTakeoff
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.fxpouch.R
import com.northfield.fxpouch.domain.model.CurrencyCatalog
import com.northfield.fxpouch.domain.model.FxExpense
import com.northfield.fxpouch.ui.components.CardStackEnvelopeDeck
import com.northfield.fxpouch.ui.components.SplitCurrencySliderCanvas
import com.northfield.fxpouch.ui.state.FxPouchUiState
import com.northfield.fxpouch.ui.theme.FxNumericBodyStyle
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DeckScreen(
    uiState: FxPouchUiState,
    onCreateTrip: () -> Unit,
    onSelectTrip: (String) -> Unit,
    onAddEnvelope: () -> Unit,
    onSelectEnvelopeIndex: (Int) -> Unit,
    onCycleEnvelope: () -> Unit,
    onEditRate: () -> Unit,
    onQuickExpense: () -> Unit,
    onSplitRatioChange: (Float) -> Unit,
    onApplySplitToLog: () -> Unit,
    onDeleteExpense: (FxExpense) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeTrip = uiState.activeTrip
    if (activeTrip == null) {
        EmptyPassportDeck(
            onCreateTrip = onCreateTrip,
            modifier = modifier,
        )
        return
    }

    val homeSym = CurrencyCatalog.symbolFor(activeTrip.homeCurrency)
    val metrics = uiState.runwayMetrics

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                uiState.trips.forEach { trip ->
                    val selected = trip.id == activeTrip.id
                    Surface(
                        onClick = { onSelectTrip(trip.id) },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("chip_trip_${trip.id}"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        border = BorderStroke(
                            1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.FlightTakeoff,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (selected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                            Text(
                                text = "${trip.name} (${trip.homeCurrency})",
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                            )
                        }
                    }
                }
                Surface(
                    onClick = onCreateTrip,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("btn_new_trip"),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = stringResource(R.string.action_new_trip),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }

        if (metrics != null) {
            item {
                val localSym = CurrencyCatalog.symbolFor(metrics.primaryLocalCurrency)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_runway_telemetry"),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            TelemetryStat(
                                label = stringResource(R.string.metric_remaining_home),
                                value = "$homeSym${"%,.2f".format(metrics.totalRemainingHome)}",
                                modifier = Modifier.weight(1f),
                            )
                            TelemetryStat(
                                label = stringResource(R.string.metric_daily_allowance),
                                value = "$localSym${"%,.0f".format(metrics.todayAllowanceLocal)} " +
                                    metrics.primaryLocalCurrency,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            TelemetryStat(
                                label = stringResource(R.string.metric_burn_rate),
                                value = "$homeSym${"%.2f".format(metrics.avgDailyBurnHome)}/d",
                                modifier = Modifier.weight(1f),
                            )
                            TelemetryStat(
                                label = stringResource(R.string.metric_runway_days),
                                value = stringResource(
                                    R.string.metric_runway_days_value,
                                    "%.1f".format(metrics.runwayDays),
                                ),
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }

        if (uiState.activeEnvelopes.isNotEmpty()) {
            item {
                CardStackEnvelopeDeck(
                    envelopes = uiState.activeEnvelopes,
                    selectedIndex = uiState.selectedEnvelopeIndex,
                    homeCurrency = activeTrip.homeCurrency,
                    onSelectIndex = onSelectEnvelopeIndex,
                    onCycleNext = onCycleEnvelope,
                    onAddEnvelope = onAddEnvelope,
                    onEditRate = onEditRate,
                    onQuickExpense = onQuickExpense,
                )
            }

            uiState.selectedEnvelope?.let { selectedEnv ->
                item {
                    SplitCurrencySliderCanvas(
                        envelope = selectedEnv,
                        homeCurrency = activeTrip.homeCurrency,
                        ratio = uiState.splitSliderRatio,
                        onRatioChange = onSplitRatioChange,
                        onApplyToLog = onApplySplitToLog,
                    )
                }
            }
        } else {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.empty_envelopes_title),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Button(
                            onClick = onAddEnvelope,
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("btn_add_envelope"),
                        ) {
                            Text(text = stringResource(R.string.action_add_envelope))
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = stringResource(R.string.ledger_section_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        if (uiState.activeExpenses.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_empty_ledger"),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Text(
                        text = stringResource(R.string.empty_ledger_message),
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            itemsIndexed(uiState.activeExpenses, key = { _, item -> item.id }) { idx, expense ->
                ExpenseLedgerCard(
                    expense = expense,
                    homeCurrency = activeTrip.homeCurrency,
                    timezoneId = activeTrip.timezoneId,
                    index = idx,
                    onDelete = { onDeleteExpense(expense) },
                )
            }
        }
    }
}

@Composable
private fun EmptyPassportDeck(
    onCreateTrip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("card_empty_onboarding"),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Public,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Text(
                            text = stringResource(R.string.empty_badge_offline),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.empty_hero_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.empty_hero_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = onCreateTrip,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("btn_empty_create_trip"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FlightTakeoff,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.size(8.dp))
                    Text(text = stringResource(R.string.action_create_first_trip))
                }
            }
        }
    }
}

@Composable
private fun TelemetryStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = FxNumericBodyStyle,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ExpenseLedgerCard(
    expense: FxExpense,
    homeCurrency: String,
    timezoneId: String,
    index: Int,
    onDelete: () -> Unit,
) {
    val localSym = CurrencyCatalog.symbolFor(expense.currencyCode)
    val homeSym = CurrencyCatalog.symbolFor(homeCurrency)
    val dateLabel = runCatching {
        val zone = ZoneId.of(timezoneId)
        DateTimeFormatter.ofPattern("MMM d • HH:mm")
            .withZone(zone)
            .format(Instant.ofEpochMilli(expense.timestampEpochMs))
    }.getOrDefault("")

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("item_expense_$index"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = expense.merchant,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${expense.category.name} • $dateLabel",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (expense.feeAmortizedHome > 0.0) {
                    Text(
                        text = stringResource(
                            R.string.ledger_amortized_fee_note,
                            "$homeSym${"%.2f".format(expense.feeAmortizedHome)} $homeCurrency",
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "$localSym${"%,.2f".format(expense.localAmount)} ${expense.currencyCode}",
                        style = FxNumericBodyStyle,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "$homeSym${"%,.2f".format(expense.homeEquivalentAmount)} $homeCurrency",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .testTag("btn_delete_expense_$index"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete_expense),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
