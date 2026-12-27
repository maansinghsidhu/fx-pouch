package com.northfield.fxpouch

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.fxpouch.domain.export.LedgerExportImport
import com.northfield.fxpouch.ui.components.QuickLogFloatingDial
import com.northfield.fxpouch.ui.screens.AtmExchangeSheet
import com.northfield.fxpouch.ui.screens.CreateEnvelopeSheet
import com.northfield.fxpouch.ui.screens.CreateTripSheet
import com.northfield.fxpouch.ui.screens.DccRatesScreen
import com.northfield.fxpouch.ui.screens.DeckScreen
import com.northfield.fxpouch.ui.screens.InsightsExportScreen
import com.northfield.fxpouch.ui.screens.PaywallSheet
import com.northfield.fxpouch.ui.screens.QuickExpenseSheet
import com.northfield.fxpouch.ui.screens.RateOverrideSheet
import com.northfield.fxpouch.ui.screens.ReceiptScannerSheet
import com.northfield.fxpouch.ui.screens.SettingsSyncSheet
import com.northfield.fxpouch.ui.state.ActiveSheet
import com.northfield.fxpouch.ui.state.FolioTab
import com.northfield.fxpouch.ui.state.FxPouchUiState
import com.northfield.fxpouch.ui.state.FxPouchViewModel
import com.northfield.fxpouch.ui.theme.FxPouchTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    private val viewModel: FxPouchViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleDeepLinkIntent(intent)

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            FxPouchTheme(
                themePreference = uiState.preferences.themePreference,
                useDynamicColor = uiState.preferences.useDynamicColor,
            ) {
                FxPouchAppRoot(
                    uiState = uiState,
                    viewModel = viewModel,
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.onResumeReconcile()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleDeepLinkIntent(intent)
    }

    private fun handleDeepLinkIntent(intent: Intent?) {
        when (intent?.action) {
            ACTION_QUICK_LOG -> {
                if (viewModel.uiState.value.activeEnvelopes.isNotEmpty()) {
                    viewModel.openSheet(ActiveSheet.QUICK_EXPENSE)
                } else {
                    viewModel.openSheet(ActiveSheet.CREATE_TRIP)
                }
            }

            ACTION_DCC_CHECK -> {
                viewModel.selectTab(FolioTab.DCC_RATES)
            }
        }
    }

    companion object {
        const val ACTION_QUICK_LOG = "com.northfield.fxpouch.ACTION_QUICK_LOG"
        const val ACTION_DCC_CHECK = "com.northfield.fxpouch.ACTION_DCC_CHECK"
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun FxPouchAppRoot(
    uiState: FxPouchUiState,
    viewModel: FxPouchViewModel,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val csvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri ->
        if (uri != null) {
            val csv = viewModel.buildActiveTripCsv().orEmpty()
            scope.launch(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(csv.toByteArray(Charsets.UTF_8))
                    }
                }.onSuccess {
                    viewModel.showBanner(context.getString(R.string.msg_csv_exported))
                }
            }
        }
    }

    val jsonExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                val payload = viewModel.exportJsonBackup()
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(payload.toByteArray(Charsets.UTF_8))
                    }
                }.onSuccess {
                    viewModel.showBanner(context.getString(R.string.msg_json_exported))
                }
            }
        }
    }

    val jsonImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                val bytes = runCatching {
                    context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                }.getOrNull()
                if (bytes == null) {
                    viewModel.showBanner(context.getString(R.string.msg_import_unreadable))
                    return@launch
                }
                if (bytes.size > LedgerExportImport.MAX_IMPORT_JSON_CHARS) {
                    viewModel.showBanner(context.getString(R.string.msg_import_too_large))
                    return@launch
                }
                viewModel.importJsonBackup(bytes.toString(Charsets.UTF_8))
            }
        }
    }

    LaunchedEffect(uiState.statusBanner) {
        val msg = uiState.statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .semantics { testTagsAsResourceId = true },
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            PassportFolioHeader(
                selectedTab = uiState.selectedTab,
                isProUnlocked = uiState.preferences.isProUnlocked,
                onSelectTab = viewModel::selectTab,
                onOpenPaywall = { viewModel.openSheet(ActiveSheet.PAYWALL) },
                onOpenSettings = { viewModel.openSheet(ActiveSheet.SETTINGS_SYNC) },
            )
        },
        floatingActionButton = {
            QuickLogFloatingDial(
                expanded = uiState.isDialExpanded,
                hasActiveTrip = uiState.activeTrip != null,
                onToggle = { viewModel.toggleDial() },
                onLogExpense = { viewModel.openSheet(ActiveSheet.QUICK_EXPENSE) },
                onLogAtmSwap = { viewModel.openSheet(ActiveSheet.ATM_EXCHANGE) },
                onScanReceipt = { viewModel.openSheet(ActiveSheet.RECEIPT_SCANNER) },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (uiState.selectedTab) {
                FolioTab.DECK -> DeckScreen(
                    uiState = uiState,
                    onCreateTrip = { viewModel.openSheet(ActiveSheet.CREATE_TRIP) },
                    onSelectTrip = viewModel::selectTrip,
                    onAddEnvelope = { viewModel.openSheet(ActiveSheet.CREATE_ENVELOPE) },
                    onSelectEnvelopeIndex = viewModel::selectEnvelopeIndex,
                    onCycleEnvelope = viewModel::cycleNextEnvelope,
                    onEditRate = { viewModel.openSheet(ActiveSheet.RATE_OVERRIDE) },
                    onQuickExpense = { viewModel.openSheet(ActiveSheet.QUICK_EXPENSE) },
                    onSplitRatioChange = viewModel::updateSplitSliderRatio,
                    onApplySplitToLog = viewModel::applySliderSplitToQuickExpense,
                    onDeleteExpense = viewModel::deleteExpense,
                )

                FolioTab.DCC_RATES -> DccRatesScreen(
                    uiState = uiState,
                    onUpdateDccInputs = viewModel::updateDccInputs,
                    onLoadAirportPreset = viewModel::loadAirportTrapPreset,
                    onOpenAtmSwap = { viewModel.openSheet(ActiveSheet.ATM_EXCHANGE) },
                    onOpenRateOverride = { viewModel.openSheet(ActiveSheet.RATE_OVERRIDE) },
                )

                FolioTab.INSIGHTS -> InsightsExportScreen(
                    uiState = uiState,
                    onExportCsv = { csvLauncher.launch("fxpouch-ledger.csv") },
                    onExportJson = { jsonExportLauncher.launch("fxpouch-backup.json") },
                    onImportJson = { jsonImportLauncher.launch(arrayOf("application/json")) },
                    onExportPdf = {
                        if (!uiState.preferences.isProUnlocked) {
                            viewModel.openSheet(ActiveSheet.PAYWALL)
                        } else {
                            scope.launch(Dispatchers.IO) {
                                val file = viewModel.generateActiveTripPdf()
                                if (file != null) {
                                    withContext(Dispatchers.Main) {
                                        val uri = FileProvider.getUriForFile(
                                            context,
                                            "${context.packageName}.fileprovider",
                                            file,
                                        )
                                        val share = Intent(Intent.ACTION_SEND).apply {
                                            type = "application/pdf"
                                            putExtra(Intent.EXTRA_STREAM, uri)
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        runCatching {
                                            context.startActivity(
                                                Intent.createChooser(
                                                    share,
                                                    context.getString(R.string.action_export_pdf_pro),
                                                ),
                                            )
                                        }
                                    }
                                    viewModel.showBanner(context.getString(R.string.msg_pdf_ready))
                                }
                            }
                        }
                    },
                    onOpenPaywall = { viewModel.openSheet(ActiveSheet.PAYWALL) },
                )
            }
        }
    }

    when (uiState.activeSheet) {
        ActiveSheet.NONE -> Unit

        ActiveSheet.CREATE_TRIP -> CreateTripSheet(
            onDismiss = viewModel::dismissSheet,
            onSave = viewModel::createTrip,
        )

        ActiveSheet.CREATE_ENVELOPE -> CreateEnvelopeSheet(
            homeCurrency = uiState.activeTrip?.homeCurrency ?: "USD",
            onDismiss = viewModel::dismissSheet,
            onSave = viewModel::addEnvelope,
        )

        ActiveSheet.QUICK_EXPENSE -> QuickExpenseSheet(
            envelopes = uiState.activeEnvelopes,
            initialEnvelopeId = uiState.selectedEnvelope?.id,
            homeCurrency = uiState.activeTrip?.homeCurrency ?: "USD",
            prefillAmount = uiState.prefillExpenseAmount,
            prefillMerchant = uiState.prefillExpenseMerchant,
            prefillCategory = uiState.prefillExpenseCategory,
            onDismiss = viewModel::dismissSheet,
            onSave = viewModel::logExpense,
        )

        ActiveSheet.ATM_EXCHANGE -> AtmExchangeSheet(
            envelopes = uiState.activeEnvelopes,
            homeCurrency = uiState.activeTrip?.homeCurrency ?: "USD",
            onDismiss = viewModel::dismissSheet,
            onSave = viewModel::logAtmWithdrawal,
        )

        ActiveSheet.RATE_OVERRIDE -> uiState.selectedEnvelope?.let { env ->
            RateOverrideSheet(
                envelope = env,
                homeCurrency = uiState.activeTrip?.homeCurrency ?: "USD",
                onDismiss = viewModel::dismissSheet,
                onSave = viewModel::updateActiveEnvelopeRates,
            )
        }

        ActiveSheet.RECEIPT_SCANNER -> ReceiptScannerSheet(
            isProUnlocked = uiState.preferences.isProUnlocked,
            isScanning = uiState.isScanningReceipt,
            lastResult = uiState.lastReceiptResult,
            onDismiss = viewModel::dismissSheet,
            onUnlockPro = { viewModel.openSheet(ActiveSheet.PAYWALL) },
            onCaptureBitmap = viewModel::scanReceiptBitmap,
            onParseSlipText = viewModel::scanReceiptText,
            onApplyToExpense = viewModel::applyScannedReceiptToExpenseSheet,
        )

        ActiveSheet.PAYWALL -> PaywallSheet(
            uiState = uiState,
            onDismiss = viewModel::dismissSheet,
            onPurchasePlan = viewModel::purchaseProPlan,
            onRestorePurchases = viewModel::restorePurchases,
            onToggleDebugPro = viewModel::setDebugProPreview,
        )

        ActiveSheet.SETTINGS_SYNC -> SettingsSyncSheet(
            uiState = uiState,
            onDismiss = viewModel::dismissSheet,
            onThemeChange = viewModel::setThemePreference,
            onDynamicColorChange = viewModel::setDynamicColor,
            onDebugProChange = viewModel::setDebugProPreview,
            onSignInGoogle = viewModel::signInGoogle,
            onSignOutGoogle = viewModel::signOutGoogle,
            onSyncCloud = viewModel::syncToCloud,
            onOpenPaywall = { viewModel.openSheet(ActiveSheet.PAYWALL) },
        )
    }
}

@Composable
private fun PassportFolioHeader(
    selectedTab: FolioTab,
    isProUnlocked: Boolean,
    onSelectTab: (FolioTab) -> Unit,
    onOpenPaywall: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                if (isProUnlocked) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Text(
                            text = stringResource(R.string.badge_pro),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onOpenPaywall,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .testTag("btn_header_pro"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WorkspacePremium,
                        contentDescription = stringResource(R.string.cd_open_pro_vault),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .testTag("btn_header_settings"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = stringResource(R.string.cd_open_settings),
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FolioTabPill(
                label = stringResource(R.string.tab_envelopes),
                selected = selectedTab == FolioTab.DECK,
                testTag = "tab_deck",
                onClick = { onSelectTab(FolioTab.DECK) },
                modifier = Modifier.weight(1f),
            )
            FolioTabPill(
                label = stringResource(R.string.tab_dcc_rates),
                selected = selectedTab == FolioTab.DCC_RATES,
                testTag = "tab_dcc",
                onClick = { onSelectTab(FolioTab.DCC_RATES) },
                modifier = Modifier.weight(1f),
            )
            FolioTabPill(
                label = stringResource(R.string.tab_insights),
                selected = selectedTab == FolioTab.INSIGHTS,
                testTag = "tab_insights",
                onClick = { onSelectTab(FolioTab.INSIGHTS) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun FolioTabPill(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primary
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
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
