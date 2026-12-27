package com.northfield.fxpouch.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.fxpouch.BuildConfig
import com.northfield.fxpouch.R
import com.northfield.fxpouch.data.billing.BillingPlan
import com.northfield.fxpouch.data.local.ThemePreference
import com.northfield.fxpouch.ui.state.FxPouchUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun PaywallSheet(
    uiState: FxPouchUiState,
    onDismiss: () -> Unit,
    onPurchasePlan: (Activity, BillingPlan) -> Unit,
    onRestorePurchases: () -> Unit,
    onToggleDebugPro: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val prices = uiState.billingState.formattedPrices

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.WorkspacePremium,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = stringResource(R.string.paywall_title),
                    style = MaterialTheme.typography.titleLarge,
                )
            }

            Text(
                text = stringResource(R.string.paywall_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            PlanOptionCard(
                title = stringResource(R.string.plan_yearly_title),
                subtitle = stringResource(R.string.plan_yearly_badge),
                price = prices[BillingPlan.YEARLY.productId] ?: BillingPlan.YEARLY.fallbackPrice,
                highlighted = true,
                testTag = "btn_buy_yearly",
                onClick = { if (activity != null) onPurchasePlan(activity, BillingPlan.YEARLY) },
            )

            PlanOptionCard(
                title = stringResource(R.string.plan_monthly_title),
                subtitle = stringResource(R.string.plan_monthly_sub),
                price = prices[BillingPlan.MONTHLY.productId] ?: BillingPlan.MONTHLY.fallbackPrice,
                highlighted = false,
                testTag = "btn_buy_monthly",
                onClick = { if (activity != null) onPurchasePlan(activity, BillingPlan.MONTHLY) },
            )

            PlanOptionCard(
                title = stringResource(R.string.plan_lifetime_title),
                subtitle = stringResource(R.string.plan_lifetime_sub),
                price = prices[BillingPlan.LIFETIME.productId] ?: BillingPlan.LIFETIME.fallbackPrice,
                highlighted = false,
                testTag = "btn_buy_lifetime",
                onClick = { if (activity != null) onPurchasePlan(activity, BillingPlan.LIFETIME) },
            )

            uiState.billingState.statusMessage?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }

            OutlinedButton(
                onClick = onRestorePurchases,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("btn_restore_purchases"),
            ) {
                Text(text = stringResource(R.string.action_restore_purchases))
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.label_debug_pro_preview),
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = stringResource(R.string.subtitle_debug_pro_preview),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = uiState.preferences.debugProOverride,
                        onCheckedChange = onToggleDebugPro,
                        modifier = Modifier.testTag("switch_debug_pro_paywall"),
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun PlanOptionCard(
    title: String,
    subtitle: String,
    price: String,
    highlighted: Boolean,
    testTag: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 64.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = if (highlighted) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest
        },
        border = BorderStroke(
            width = if (highlighted) 1.5.dp else 1.dp,
            color = if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = price,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun SettingsSyncSheet(
    uiState: FxPouchUiState,
    onDismiss: () -> Unit,
    onThemeChange: (ThemePreference) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onDebugProChange: (Boolean) -> Unit,
    onSignInGoogle: (Activity) -> Unit,
    onSignOutGoogle: () -> Unit,
    onSyncCloud: () -> Unit,
    onOpenPaywall: () -> Unit,
) {
    val context = LocalContext.current
    val activity = context as? Activity

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.titleLarge,
            )

            Text(
                text = stringResource(R.string.settings_theme_label),
                style = MaterialTheme.typography.labelLarge,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemePreference.entries.forEach { pref ->
                    FilterChip(
                        selected = uiState.preferences.themePreference == pref,
                        onClick = { onThemeChange(pref) },
                        label = { Text(pref.name) },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("chip_theme_${pref.name}"),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.settings_dynamic_color),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Switch(
                    checked = uiState.preferences.useDynamicColor,
                    onCheckedChange = onDynamicColorChange,
                    modifier = Modifier.testTag("switch_dynamic_color"),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.label_debug_pro_preview),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Text(
                        text = stringResource(R.string.subtitle_debug_pro_preview),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = uiState.preferences.debugProOverride,
                    onCheckedChange = onDebugProChange,
                    modifier = Modifier.testTag("switch_debug_pro_settings"),
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = if (uiState.cloudState.signedInUid != null) {
                                Icons.Outlined.CloudDone
                            } else {
                                Icons.Outlined.CloudUpload
                            },
                            contentDescription = null,
                        )
                        Text(
                            text = stringResource(R.string.settings_cloud_sync_title),
                            style = MaterialTheme.typography.titleSmall,
                        )
                    }
                    Text(
                        text = if (uiState.cloudState.signedInUid != null) {
                            stringResource(
                                R.string.settings_signed_in_as,
                                uiState.cloudState.displayEmail ?: uiState.cloudState.signedInUid.orEmpty(),
                            )
                        } else {
                            stringResource(R.string.settings_cloud_sync_optional_desc)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    if (uiState.cloudState.signedInUid == null) {
                        Button(
                            onClick = { if (activity != null) onSignInGoogle(activity) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("btn_google_signin"),
                        ) {
                            Text(text = stringResource(R.string.action_google_signin))
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = {
                                    if (uiState.preferences.isProUnlocked) {
                                        onSyncCloud()
                                    } else {
                                        onOpenPaywall()
                                    }
                                },
                                enabled = !uiState.cloudState.isSyncing,
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("btn_cloud_sync"),
                            ) {
                                Text(text = stringResource(R.string.action_sync_now))
                            }
                            OutlinedButton(
                                onClick = onSignOutGoogle,
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("btn_google_signout"),
                            ) {
                                Text(text = stringResource(R.string.action_sign_out))
                            }
                        }
                    }

                    uiState.cloudState.statusMessage?.let { status ->
                        Text(
                            text = status,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = {
                        val intent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#fx-pouch"),
                        )
                        runCatching { context.startActivity(intent) }
                    },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PrivacyTip,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.size(6.dp))
                    Text(text = stringResource(R.string.action_privacy_policy))
                }
                Text(
                    text = "v${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}
