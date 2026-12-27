package com.northfield.fxpouch.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CurrencyExchange
import androidx.compose.material.icons.outlined.DocumentScanner
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.fxpouch.R

@Composable
fun QuickLogFloatingDial(
    expanded: Boolean,
    hasActiveTrip: Boolean,
    onToggle: () -> Unit,
    onLogExpense: () -> Unit,
    onLogAtmSwap: () -> Unit,
    onScanReceipt: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!hasActiveTrip) return

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
        ) {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                DialOptionRow(
                    label = stringResource(R.string.dial_scan_receipt),
                    icon = Icons.Outlined.DocumentScanner,
                    testTag = "dial_action_scan",
                    onClick = onScanReceipt,
                )
                DialOptionRow(
                    label = stringResource(R.string.dial_atm_exchange),
                    icon = Icons.Outlined.CurrencyExchange,
                    testTag = "dial_action_atm",
                    onClick = onLogAtmSwap,
                )
                DialOptionRow(
                    label = stringResource(R.string.dial_log_expense),
                    icon = Icons.Outlined.ReceiptLong,
                    testTag = "dial_action_expense",
                    onClick = onLogExpense,
                )
            }
        }

        FloatingActionButton(
            onClick = onToggle,
            modifier = Modifier
                .defaultMinSize(minWidth = 56.dp, minHeight = 56.dp)
                .testTag("fab_quick_log_dial"),
            containerColor = MaterialTheme.colorScheme.secondary,
            contentColor = MaterialTheme.colorScheme.onSecondary,
            shape = RoundedCornerShape(18.dp),
        ) {
            Icon(
                imageVector = if (expanded) Icons.Outlined.Close else Icons.Outlined.Add,
                contentDescription = stringResource(R.string.cd_quick_log_dial),
            )
        }
    }
}

@Composable
private fun DialOptionRow(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    testTag: String,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Surface(
            onClick = onClick,
            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            shadowElevation = 3.dp,
        ) {
            Text(
                text = label,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        SmallFloatingActionButton(
            onClick = onClick,
            modifier = Modifier
                .size(48.dp)
                .testTag(testTag),
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ) {
            Icon(imageVector = icon, contentDescription = label)
        }
    }
}
