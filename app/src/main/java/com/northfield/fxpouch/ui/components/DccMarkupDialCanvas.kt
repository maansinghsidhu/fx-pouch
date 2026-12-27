package com.northfield.fxpouch.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.fxpouch.R
import com.northfield.fxpouch.domain.model.CurrencyCatalog
import com.northfield.fxpouch.domain.model.DccEvaluation
import com.northfield.fxpouch.ui.theme.FxNumericBodyStyle
import com.northfield.fxpouch.ui.theme.FxNumericDisplayStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun DccMarkupDialCanvas(
    evaluation: DccEvaluation,
    homeCurrency: String,
    localCurrency: String,
    modifier: Modifier = Modifier,
) {
    // Map markup percentage [-2% .. +15%] to [0f .. 1f]
    val normalized = ((evaluation.dccMarkupPercent.toFloat() + 2f) / 17f).coerceIn(0f, 1f)
    val animatedNeedle by animateFloatAsState(
        targetValue = normalized,
        animationSpec = tween(durationMillis = 380),
        label = "dccNeedle",
    )

    val tealColor = MaterialTheme.colorScheme.primary
    val amberColor = MaterialTheme.colorScheme.tertiary
    val crimsonColor = MaterialTheme.colorScheme.secondary
    val trackBg = MaterialTheme.colorScheme.surfaceContainerHighest
    val inkColor = MaterialTheme.colorScheme.onSurface

    val homeSymbol = CurrencyCatalog.symbolFor(homeCurrency)
    val localSymbol = CurrencyCatalog.symbolFor(localCurrency)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("card_dcc_dial"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(
            width = 1.5.dp,
            color = if (evaluation.shouldPayLocal) crimsonColor else tealColor,
        ),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp),
                contentAlignment = Alignment.BottomCenter,
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(165.dp)
                        .testTag("canvas_dcc_dial"),
                ) {
                    val strokeW = 18.dp.toPx()
                    val diameter = (size.width * 0.72f).coerceAtMost(size.height * 1.65f)
                    val topLeft = Offset(
                        x = (size.width - diameter) / 2f,
                        y = size.height - diameter / 2f - 12.dp.toPx(),
                    )
                    val arcSize = Size(diameter, diameter)

                    drawArc(
                        color = trackBg,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round),
                    )
                    // Fair zone (-2% .. +1.5% -> ~38 deg)
                    drawArc(
                        color = tealColor,
                        startAngle = 180f,
                        sweepAngle = 38f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Butt),
                    )
                    // Caution zone (+1.5% .. +3.5% -> ~22 deg)
                    drawArc(
                        color = amberColor,
                        startAngle = 218f,
                        sweepAngle = 24f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Butt),
                    )
                    // DCC Trap zone (+3.5% .. +15% -> 118 deg)
                    drawArc(
                        color = crimsonColor,
                        startAngle = 242f,
                        sweepAngle = 118f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round),
                    )

                    // Needle angle: 180 deg (left) to 360 deg (right)
                    val angleDeg = 180f + animatedNeedle * 180f
                    val angleRad = angleDeg * (PI / 180.0)
                    val center = Offset(
                        x = topLeft.x + diameter / 2f,
                        y = topLeft.y + diameter / 2f,
                    )
                    val needleLen = (diameter / 2f) - strokeW * 0.7f
                    val tip = Offset(
                        x = center.x + (needleLen * cos(angleRad)).toFloat(),
                        y = center.y + (needleLen * sin(angleRad)).toFloat(),
                    )
                    drawLine(
                        color = inkColor,
                        start = center,
                        end = tip,
                        strokeWidth = 4.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                    drawCircle(
                        color = if (evaluation.shouldPayLocal) crimsonColor else tealColor,
                        radius = 8.dp.toPx(),
                        center = center,
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(bottom = 24.dp),
                ) {
                    Text(
                        text = "%+.2f%%".format(evaluation.dccMarkupPercent),
                        style = FxNumericDisplayStyle,
                        color = if (evaluation.shouldPayLocal) crimsonColor else tealColor,
                        modifier = Modifier.testTag("text_dcc_markup_pct"),
                    )
                    Text(
                        text = stringResource(R.string.dcc_dial_markup_caption),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = if (evaluation.shouldPayLocal) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                },
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = stringResource(
                            if (evaluation.shouldPayLocal) {
                                R.string.dcc_verdict_pay_local
                            } else {
                                R.string.dcc_verdict_fair
                            },
                            localCurrency,
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (evaluation.shouldPayLocal) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        },
                        modifier = Modifier.testTag("text_dcc_verdict"),
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (evaluation.shouldPayLocal) {
                            stringResource(
                                R.string.dcc_loss_savings_format,
                                "$homeSymbol${"%.2f".format(evaluation.dccHiddenCostHome)} $homeCurrency",
                                "$localSymbol${"%,.0f".format(evaluation.localBillAmount)} $localCurrency",
                            )
                        } else {
                            stringResource(
                                R.string.dcc_fair_detail_format,
                                "$homeSymbol${"%.2f".format(evaluation.trueMidMarketHome)} $homeCurrency",
                            )
                        },
                        style = FxNumericBodyStyle,
                        color = if (evaluation.shouldPayLocal) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        },
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.dcc_true_mid_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "$homeSymbol${"%.2f".format(evaluation.trueMidMarketHome)} $homeCurrency",
                        style = FxNumericBodyStyle,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = stringResource(R.string.dcc_bank_fee_total_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "$homeSymbol${"%.2f".format(evaluation.cardWithBankFeeHome)} $homeCurrency",
                        style = FxNumericBodyStyle,
                    )
                }
            }
        }
    }
}
