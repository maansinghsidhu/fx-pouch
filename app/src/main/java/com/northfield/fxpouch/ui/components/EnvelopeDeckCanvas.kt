package com.northfield.fxpouch.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.fxpouch.R
import com.northfield.fxpouch.domain.engine.FxLedgerEngine
import com.northfield.fxpouch.domain.model.CurrencyCatalog
import com.northfield.fxpouch.domain.model.CurrencyEnvelope
import com.northfield.fxpouch.domain.model.EnvelopeKind
import com.northfield.fxpouch.ui.theme.FxNumericBodyStyle
import com.northfield.fxpouch.ui.theme.FxNumericDisplayStyle
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CardStackEnvelopeDeck(
    envelopes: List<CurrencyEnvelope>,
    selectedIndex: Int,
    homeCurrency: String,
    onSelectIndex: (Int) -> Unit,
    onCycleNext: () -> Unit,
    onAddEnvelope: () -> Unit,
    onEditRate: () -> Unit,
    onQuickExpense: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (envelopes.isEmpty()) return
    val safeIndex = selectedIndex.coerceIn(0, envelopes.lastIndex)
    val active = envelopes[safeIndex]
    val homeSymbol = CurrencyCatalog.symbolFor(homeCurrency)
    val localSymbol = CurrencyCatalog.symbolFor(active.currencyCode)
    val homeEquivalent = FxLedgerEngine.localToHome(
        active.remainingLocalAmount,
        active.effectiveLocalPerHome,
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.deck_section_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilledTonalButton(
                    onClick = onAddEnvelope,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("btn_add_envelope"),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.size(4.dp))
                    Text(
                        text = stringResource(R.string.action_add_envelope),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Selector strip for multi-envelope decks
        if (envelopes.size > 1) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                envelopes.forEachIndexed { idx, env ->
                    val selected = idx == safeIndex
                    Surface(
                        onClick = { onSelectIndex(idx) },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("chip_envelope_$idx"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            },
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = if (env.kind == EnvelopeKind.CASH) {
                                    Icons.Outlined.AccountBalanceWallet
                                } else {
                                    Icons.Outlined.CreditCard
                                },
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (selected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                            Text(
                                text = "${env.currencyCode} · ${env.label}",
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        // Stacked Tactile Card Deck Visual
        Box(modifier = Modifier.fillMaxWidth()) {
            if (envelopes.size > 2) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .offset(y = 14.dp)
                        .height(160.dp),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {}
            }
            if (envelopes.size > 1) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                        .offset(y = 7.dp)
                        .height(164.dp),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {}
            }

            // Active Front Envelope Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("card_active_envelope"),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                shadowElevation = 2.dp,
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (active.kind == EnvelopeKind.CASH) {
                                    MaterialTheme.colorScheme.tertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.primaryContainer
                                },
                            ) {
                                Text(
                                    text = stringResource(
                                        if (active.kind == EnvelopeKind.CASH) {
                                            R.string.kind_cash_stamp
                                        } else {
                                            R.string.kind_card_stamp
                                        },
                                    ),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active.kind == EnvelopeKind.CASH) {
                                        MaterialTheme.colorScheme.onTertiaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    },
                                )
                            }
                            Text(
                                text = active.label,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (envelopes.size > 1) {
                                IconButton(
                                    onClick = onCycleNext,
                                    modifier = Modifier
                                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                        .testTag("btn_cycle_envelope"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.SwapHoriz,
                                        contentDescription = stringResource(R.string.cd_cycle_envelope),
                                    )
                                }
                            }
                            IconButton(
                                onClick = onEditRate,
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .testTag("btn_edit_rate"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = stringResource(R.string.cd_edit_rate),
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = "$localSymbol${"%,.2f".format(active.remainingLocalAmount)} ${active.currencyCode}",
                        style = FxNumericDisplayStyle,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("text_active_envelope_balance"),
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = stringResource(
                            R.string.envelope_home_equiv_format,
                            "$homeSymbol${"%,.2f".format(homeEquivalent)} $homeCurrency",
                            "1 $homeCurrency = ${"%.2f".format(active.effectiveLocalPerHome)} ${active.currencyCode}",
                        ),
                        style = FxNumericBodyStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    if (active.customRateOverride != null) {
                        Spacer(Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                        ) {
                            Text(
                                text = stringResource(R.string.badge_effective_amortized_rate),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Button(
                        onClick = onQuickExpense,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("btn_envelope_log_expense"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ReceiptLong,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.size(8.dp))
                        Text(text = stringResource(R.string.action_log_expense_from_envelope))
                    }
                }
            }
        }
    }
}

@Composable
fun SplitCurrencySliderCanvas(
    envelope: CurrencyEnvelope,
    homeCurrency: String,
    ratio: Float,
    onRatioChange: (Float) -> Unit,
    onApplyToLog: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    var lastNotch by remember { mutableIntStateOf((ratio * 10f).roundToInt()) }

    val clampedRatio = ratio.coerceIn(0.05f, 1.0f)
    val splitLocal = FxLedgerEngine.roundMoney(envelope.remainingLocalAmount * clampedRatio.toDouble(), 2)
    val splitHome = FxLedgerEngine.localToHome(splitLocal, envelope.effectiveLocalPerHome)
    val localSym = CurrencyCatalog.symbolFor(envelope.currencyCode)
    val homeSym = CurrencyCatalog.symbolFor(homeCurrency)

    val trackBase = MaterialTheme.colorScheme.surfaceContainerHighest
    val trackFill = MaterialTheme.colorScheme.primary
    val notchColor = MaterialTheme.colorScheme.outline
    val thumbColor = MaterialTheme.colorScheme.secondary

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.slider_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "${(clampedRatio * 100).roundToInt()}%",
                    style = FxNumericBodyStyle,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Spacer(Modifier.height(6.dp))

            Text(
                text = "$localSym${"%,.2f".format(splitLocal)} ${envelope.currencyCode}  ≈  " +
                    "$homeSym${"%,.2f".format(splitHome)} $homeCurrency",
                style = FxNumericBodyStyle,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Spacer(Modifier.height(10.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("canvas_split_slider")
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            val newRatio = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0.05f, 1.0f)
                            val notch = (newRatio * 10f).roundToInt()
                            if (notch != lastNotch) {
                                lastNotch = notch
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onRatioChange(newRatio)
                        }
                    }
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures { change, _ ->
                            change.consume()
                            val newRatio = (change.position.x / size.width.coerceAtLeast(1))
                                .coerceIn(0.05f, 1.0f)
                            val notch = (newRatio * 10f).roundToInt()
                            if (notch != lastNotch) {
                                lastNotch = notch
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onRatioChange(newRatio)
                        }
                    },
            ) {
                val trackHeight = 14.dp.toPx()
                val cy = size.height / 2f
                val pad = 12.dp.toPx()
                val usableW = (size.width - pad * 2f).coerceAtLeast(1f)

                drawRoundRect(
                    color = trackBase,
                    topLeft = Offset(pad, cy - trackHeight / 2f),
                    size = Size(usableW, trackHeight),
                    cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f),
                )

                val activeW = usableW * clampedRatio
                drawRoundRect(
                    color = trackFill,
                    topLeft = Offset(pad, cy - trackHeight / 2f),
                    size = Size(activeW, trackHeight),
                    cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f),
                )

                for (step in 1..9) {
                    val nx = pad + usableW * (step / 10f)
                    drawLine(
                        color = notchColor.copy(alpha = 0.45f),
                        start = Offset(nx, cy - 12.dp.toPx()),
                        end = Offset(nx, cy + 12.dp.toPx()),
                        strokeWidth = 1.5.dp.toPx(),
                    )
                }

                val thumbX = pad + activeW
                drawCircle(
                    color = Color.White,
                    radius = 13.dp.toPx(),
                    center = Offset(thumbX, cy),
                )
                drawCircle(
                    color = thumbColor,
                    radius = 9.dp.toPx(),
                    center = Offset(thumbX, cy),
                )
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(0.10f, 0.25f, 0.50f).forEach { preset ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.outlineVariant,
                                    RoundedCornerShape(10.dp),
                                )
                                .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                                .clickable { onRatioChange(preset) }
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "${(preset * 100).roundToInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                }

                FilledTonalButton(
                    onClick = onApplyToLog,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("btn_apply_split_to_log"),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text(
                        text = stringResource(R.string.action_use_split_amount),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
