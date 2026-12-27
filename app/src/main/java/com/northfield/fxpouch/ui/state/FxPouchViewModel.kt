package com.northfield.fxpouch.ui.state

import android.app.Activity
import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.northfield.fxpouch.data.ai.ReceiptOcrRepository
import com.northfield.fxpouch.data.billing.BillingPlan
import com.northfield.fxpouch.data.billing.BillingRepository
import com.northfield.fxpouch.data.billing.BillingUiState
import com.northfield.fxpouch.data.export.AndroidPdfExporter
import com.northfield.fxpouch.data.local.AppPreferences
import com.northfield.fxpouch.data.local.FxPouchDatabase
import com.northfield.fxpouch.data.local.PreferencesStore
import com.northfield.fxpouch.data.local.ThemePreference
import com.northfield.fxpouch.data.repository.FxPouchRepository
import com.northfield.fxpouch.data.sync.CloudAccountState
import com.northfield.fxpouch.data.sync.CloudSyncRepository
import com.northfield.fxpouch.domain.engine.FxLedgerEngine
import com.northfield.fxpouch.domain.export.LedgerExportImport
import com.northfield.fxpouch.domain.model.CurrencyCatalog
import com.northfield.fxpouch.domain.model.CurrencyEnvelope
import com.northfield.fxpouch.domain.model.DccEvaluation
import com.northfield.fxpouch.domain.model.EnvelopeKind
import com.northfield.fxpouch.domain.model.ExpenseCategory
import com.northfield.fxpouch.domain.model.FxExpense
import com.northfield.fxpouch.domain.model.ReceiptExtractionResult
import com.northfield.fxpouch.domain.model.Trip
import com.northfield.fxpouch.domain.model.TripRunwayMetrics
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.time.Clock

enum class FolioTab {
    DECK,
    DCC_RATES,
    INSIGHTS,
}

enum class ActiveSheet {
    NONE,
    CREATE_TRIP,
    CREATE_ENVELOPE,
    QUICK_EXPENSE,
    ATM_EXCHANGE,
    RECEIPT_SCANNER,
    PAYWALL,
    SETTINGS_SYNC,
    RATE_OVERRIDE,
}

data class DccCalculatorInputs(
    val localBillText: String = "12000",
    val midMarketRateText: String = "152.40",
    val dccOfferedHomeText: String = "85.50",
    val cardFxFeeText: String = "0.0",
) {
    fun evaluate(): DccEvaluation = FxLedgerEngine.evaluateDcc(
        localBillAmount = localBillText.toDoubleOrNull() ?: 0.0,
        midMarketLocalPerHome = midMarketRateText.toDoubleOrNull() ?: 1.0,
        dccOfferedHomeAmount = dccOfferedHomeText.toDoubleOrNull() ?: 0.0,
        cardFxFeePercent = cardFxFeeText.toDoubleOrNull() ?: 0.0,
    )
}

data class FxPouchUiState(
    val selectedTab: FolioTab = FolioTab.DECK,
    val activeSheet: ActiveSheet = ActiveSheet.NONE,
    val isDialExpanded: Boolean = false,
    val trips: List<Trip> = emptyList(),
    val activeTrip: Trip? = null,
    val activeEnvelopes: List<CurrencyEnvelope> = emptyList(),
    val selectedEnvelopeIndex: Int = 0,
    val activeExpenses: List<FxExpense> = emptyList(),
    val allExpenses: List<FxExpense> = emptyList(),
    val runwayMetrics: TripRunwayMetrics? = null,
    val categoryBreakdownHome: Map<ExpenseCategory, Double> = emptyMap(),
    val splitSliderRatio: Float = 0.25f,
    val prefillExpenseAmount: String = "",
    val prefillExpenseMerchant: String = "",
    val prefillExpenseCategory: ExpenseCategory = ExpenseCategory.FOOD,
    val dccInputs: DccCalculatorInputs = DccCalculatorInputs(),
    val dccEvaluation: DccEvaluation = DccCalculatorInputs().evaluate(),
    val preferences: AppPreferences = AppPreferences(),
    val billingState: BillingUiState = BillingUiState(),
    val cloudState: CloudAccountState = CloudAccountState(),
    val isScanningReceipt: Boolean = false,
    val lastReceiptResult: ReceiptExtractionResult? = null,
    val statusBanner: String? = null,
) {
    val selectedEnvelope: CurrencyEnvelope?
        get() {
            val maxIdx = (activeEnvelopes.size - 1).coerceAtLeast(0)
            return activeEnvelopes.getOrNull(selectedEnvelopeIndex.coerceIn(0, maxIdx))
        }
}

private data class LocalViewState(
    val selectedTab: FolioTab = FolioTab.DECK,
    val activeSheet: ActiveSheet = ActiveSheet.NONE,
    val isDialExpanded: Boolean = false,
    val selectedEnvelopeIndex: Int = 0,
    val splitSliderRatio: Float = 0.25f,
    val prefillExpenseAmount: String = "",
    val prefillExpenseMerchant: String = "",
    val prefillExpenseCategory: ExpenseCategory = ExpenseCategory.FOOD,
    val dccInputs: DccCalculatorInputs = DccCalculatorInputs(),
    val isScanningReceipt: Boolean = false,
    val lastReceiptResult: ReceiptExtractionResult? = null,
    val statusBanner: String? = null,
)

class FxPouchViewModel @JvmOverloads constructor(
    application: Application,
    private val clock: Clock = Clock.systemDefaultZone(),
) : AndroidViewModel(application) {

    private val database = FxPouchDatabase.getInstance(application)
    private val preferencesStore = PreferencesStore(application)
    private val repository = FxPouchRepository(
        context = application,
        dao = database.fxDao(),
        preferencesStore = preferencesStore,
        clock = clock,
    )
    private val billingRepository = BillingRepository(application, preferencesStore)
    private val receiptOcrRepository = ReceiptOcrRepository(application)
    private val cloudSyncRepository = CloudSyncRepository(application, preferencesStore)

    private val localView = MutableStateFlow(LocalViewState())

    val uiState: StateFlow<FxPouchUiState> = combine(
        localView,
        repository.tripsFlow,
        repository.allEnvelopesFlow,
        repository.allExpensesFlow,
        preferencesStore.preferencesFlow,
    ) { local, trips, allEnvelopes, allExpenses, prefs ->
        val activeTrip = trips.firstOrNull { it.id == prefs.activeTripId } ?: trips.firstOrNull()
        val tripEnvelopes = if (activeTrip != null) {
            allEnvelopes.filter { it.tripId == activeTrip.id }
        } else {
            emptyList()
        }
        val tripExpenses = if (activeTrip != null) {
            allExpenses.filter { it.tripId == activeTrip.id }
        } else {
            emptyList()
        }
        val clampedIdx = if (tripEnvelopes.isEmpty()) {
            0
        } else {
            local.selectedEnvelopeIndex.coerceIn(0, tripEnvelopes.lastIndex)
        }
        val activeEnvId = tripEnvelopes.getOrNull(clampedIdx)?.id
        val runway = activeTrip?.let {
            FxLedgerEngine.computeTripRunway(
                trip = it,
                envelopes = tripEnvelopes,
                expenses = tripExpenses,
                activeEnvelopeId = activeEnvId,
                clock = clock,
            )
        }
        FxPouchUiState(
            selectedTab = local.selectedTab,
            activeSheet = local.activeSheet,
            isDialExpanded = local.isDialExpanded,
            trips = trips,
            activeTrip = activeTrip,
            activeEnvelopes = tripEnvelopes,
            selectedEnvelopeIndex = clampedIdx,
            activeExpenses = tripExpenses,
            allExpenses = allExpenses,
            runwayMetrics = runway,
            categoryBreakdownHome = FxLedgerEngine.categoryBreakdownHome(tripExpenses),
            splitSliderRatio = local.splitSliderRatio,
            prefillExpenseAmount = local.prefillExpenseAmount,
            prefillExpenseMerchant = local.prefillExpenseMerchant,
            prefillExpenseCategory = local.prefillExpenseCategory,
            dccInputs = local.dccInputs,
            dccEvaluation = local.dccInputs.evaluate(),
            preferences = prefs,
            billingState = billingRepository.state.value,
            cloudState = cloudSyncRepository.accountState.value,
            isScanningReceipt = local.isScanningReceipt,
            lastReceiptResult = local.lastReceiptResult,
            statusBanner = local.statusBanner,
        )
    }.combine(billingRepository.state) { state, billing ->
        state.copy(billingState = billing)
    }.combine(cloudSyncRepository.accountState) { state, cloud ->
        state.copy(cloudState = cloud)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FxPouchUiState(),
    )

    init {
        billingRepository.connectAndReconcile()
        viewModelScope.launch {
            cloudSyncRepository.refreshSession()
        }
    }

    fun onResumeReconcile() {
        billingRepository.connectAndReconcile()
        viewModelScope.launch {
            cloudSyncRepository.refreshSession()
        }
    }

    fun selectTab(tab: FolioTab) {
        localView.update { it.copy(selectedTab = tab, isDialExpanded = false) }
    }

    fun toggleDial(expanded: Boolean? = null) {
        localView.update { it.copy(isDialExpanded = expanded ?: !it.isDialExpanded) }
    }

    fun openSheet(sheet: ActiveSheet) {
        localView.update { it.copy(activeSheet = sheet, isDialExpanded = false) }
    }

    fun dismissSheet() {
        localView.update {
            it.copy(
                activeSheet = ActiveSheet.NONE,
                prefillExpenseAmount = "",
                prefillExpenseMerchant = "",
                prefillExpenseCategory = ExpenseCategory.FOOD,
            )
        }
    }

    fun selectEnvelopeIndex(index: Int) {
        localView.update { it.copy(selectedEnvelopeIndex = index.coerceAtLeast(0)) }
    }

    fun cycleNextEnvelope() {
        val count = uiState.value.activeEnvelopes.size
        if (count <= 1) return
        localView.update {
            it.copy(selectedEnvelopeIndex = (it.selectedEnvelopeIndex + 1) % count)
        }
    }

    fun updateSplitSliderRatio(ratio: Float) {
        localView.update { it.copy(splitSliderRatio = ratio.coerceIn(0.05f, 1.0f)) }
    }

    fun applySliderSplitToQuickExpense() {
        val state = uiState.value
        val env = state.selectedEnvelope ?: return
        val previewLocal = FxLedgerEngine.roundMoney(
            env.remainingLocalAmount * state.splitSliderRatio.toDouble(),
            2,
        )
        localView.update {
            it.copy(
                prefillExpenseAmount = if (previewLocal > 0.0) "%.2f".format(previewLocal) else "",
                prefillExpenseMerchant = "",
                prefillExpenseCategory = ExpenseCategory.FOOD,
                activeSheet = ActiveSheet.QUICK_EXPENSE,
                isDialExpanded = false,
            )
        }
    }

    fun selectTrip(tripId: String) {
        viewModelScope.launch {
            preferencesStore.setActiveTripId(tripId)
            localView.update { it.copy(selectedEnvelopeIndex = 0) }
            repository.refreshWidgetSnapshotForTrip(tripId)
        }
    }

    fun createTrip(
        name: String,
        homeCurrency: String,
        localCurrency: String,
        initialBudgetLocal: Double,
        kind: EnvelopeKind,
        durationDays: Int,
    ) {
        viewModelScope.launch {
            val trip = repository.createTripWithInitialEnvelope(
                name = name,
                homeCurrency = homeCurrency,
                localCurrency = localCurrency,
                initialLocalBudget = initialBudgetLocal,
                envelopeKind = kind,
                durationDays = durationDays,
            )
            val estRate = CurrencyCatalog.estimateRate(trip.homeCurrency, localCurrency)
            val sampleLocal = FxLedgerEngine.roundMoney(100.0 * estRate, 0)
            val sampleOffered = FxLedgerEngine.roundMoney(100.0 * 1.075, 2)
            localView.update {
                it.copy(
                    activeSheet = ActiveSheet.NONE,
                    selectedEnvelopeIndex = 0,
                    dccInputs = DccCalculatorInputs(
                        localBillText = "%.0f".format(sampleLocal),
                        midMarketRateText = "%.2f".format(estRate),
                        dccOfferedHomeText = "%.2f".format(sampleOffered),
                        cardFxFeeText = "0.0",
                    ),
                )
            }
        }
    }

    fun deleteActiveTrip() {
        val trip = uiState.value.activeTrip ?: return
        viewModelScope.launch {
            repository.deleteTrip(trip.id)
            localView.update { it.copy(selectedEnvelopeIndex = 0, statusBanner = "Deleted trip ${trip.name}.") }
        }
    }

    fun addEnvelope(
        label: String,
        currencyCode: String,
        kind: EnvelopeKind,
        initialLocalAmount: Double,
        midMarketRate: Double,
    ) {
        val trip = uiState.value.activeTrip ?: return
        viewModelScope.launch {
            repository.addEnvelope(
                tripId = trip.id,
                label = label,
                currencyCode = currencyCode,
                kind = kind,
                initialLocalAmount = initialLocalAmount,
                midMarketLocalPerHome = midMarketRate,
            )
            localView.update { it.copy(activeSheet = ActiveSheet.NONE, selectedEnvelopeIndex = 0) }
        }
    }

    fun updateActiveEnvelopeRates(midMarketRate: Double, customBoothRate: Double?) {
        val env = uiState.value.selectedEnvelope ?: return
        viewModelScope.launch {
            repository.updateEnvelopeRateOverride(
                envelopeId = env.id,
                midMarketRate = midMarketRate,
                customBoothOverride = customBoothRate,
            )
            localView.update { it.copy(activeSheet = ActiveSheet.NONE) }
        }
    }

    fun logExpense(
        envelopeId: String,
        merchant: String,
        category: ExpenseCategory,
        localAmount: Double,
        note: String,
    ) {
        val trip = uiState.value.activeTrip ?: return
        viewModelScope.launch {
            repository.logExpense(
                tripId = trip.id,
                envelopeId = envelopeId,
                merchant = merchant,
                category = category,
                localAmount = localAmount,
                note = note,
            )
            localView.update {
                it.copy(
                    activeSheet = ActiveSheet.NONE,
                    prefillExpenseAmount = "",
                    prefillExpenseMerchant = "",
                )
            }
        }
    }

    fun deleteExpense(expense: FxExpense) {
        viewModelScope.launch {
            repository.deleteExpense(expense)
        }
    }

    fun logAtmWithdrawal(
        sourceCardEnvelopeId: String?,
        targetCashEnvelopeId: String,
        withdrawnLocal: Double,
        bankRate: Double,
        flatFeeHome: Double,
        percentFee: Double,
    ) {
        val trip = uiState.value.activeTrip ?: return
        viewModelScope.launch {
            repository.logAtmWithdrawal(
                tripId = trip.id,
                sourceCardEnvelopeId = sourceCardEnvelopeId,
                targetCashEnvelopeId = targetCashEnvelopeId,
                withdrawnLocal = withdrawnLocal,
                bankRateLocalPerHome = bankRate,
                atmFlatFeeHome = flatFeeHome,
                atmPercentFee = percentFee,
            )
            localView.update {
                it.copy(
                    activeSheet = ActiveSheet.NONE,
                    statusBanner = "Cash envelope updated with amortized ATM rate.",
                )
            }
        }
    }

    fun updateDccInputs(
        localBillText: String? = null,
        midMarketRateText: String? = null,
        dccOfferedHomeText: String? = null,
        cardFxFeeText: String? = null,
    ) {
        localView.update { state ->
            val current = state.dccInputs
            state.copy(
                dccInputs = current.copy(
                    localBillText = localBillText ?: current.localBillText,
                    midMarketRateText = midMarketRateText ?: current.midMarketRateText,
                    dccOfferedHomeText = dccOfferedHomeText ?: current.dccOfferedHomeText,
                    cardFxFeeText = cardFxFeeText ?: current.cardFxFeeText,
                ),
            )
        }
    }

    fun loadAirportTrapPreset() {
        val env = uiState.value.selectedEnvelope
        val rate = env?.effectiveLocalPerHome ?: 152.40
        val localAmount = FxLedgerEngine.roundMoney(100.0 * rate, 0)
        val inflatedOffered = FxLedgerEngine.roundMoney(108.90, 2)
        updateDccInputs(
            localBillText = "%.0f".format(localAmount),
            midMarketRateText = "%.2f".format(rate),
            dccOfferedHomeText = "%.2f".format(inflatedOffered),
            cardFxFeeText = "0.0",
        )
    }

    fun scanReceiptBitmap(bitmap: Bitmap?) {
        val fallbackCode = uiState.value.selectedEnvelope?.currencyCode ?: "JPY"
        viewModelScope.launch {
            localView.update { it.copy(isScanningReceipt = true) }
            val result = receiptOcrRepository.extractFromReceiptImage(bitmap, fallbackCode)
            localView.update { it.copy(isScanningReceipt = false, lastReceiptResult = result) }
        }
    }

    fun scanReceiptText(rawText: String) {
        val fallbackCode = uiState.value.selectedEnvelope?.currencyCode ?: "JPY"
        viewModelScope.launch {
            localView.update { it.copy(isScanningReceipt = true) }
            val result = receiptOcrRepository.extractFromReceiptText(rawText, fallbackCode)
            localView.update { it.copy(isScanningReceipt = false, lastReceiptResult = result) }
        }
    }

    fun applyScannedReceiptToExpenseSheet() {
        val result = uiState.value.lastReceiptResult ?: return
        localView.update {
            it.copy(
                prefillExpenseAmount = "%.2f".format(result.totalLocalAmount),
                prefillExpenseMerchant = result.merchant,
                prefillExpenseCategory = result.category,
                activeSheet = ActiveSheet.QUICK_EXPENSE,
            )
        }
    }

    fun buildActiveTripCsv(): String? {
        val state = uiState.value
        val trip = state.activeTrip ?: return null
        return LedgerExportImport.exportTripCsv(trip, state.activeEnvelopes, state.activeExpenses)
    }

    suspend fun exportJsonBackup(): String = repository.exportAllBackupJson()

    fun importJsonBackup(rawJson: String) {
        viewModelScope.launch {
            val res = repository.importBackupJson(rawJson)
            localView.update { state ->
                res.fold(
                    onSuccess = { payload ->
                        state.copy(
                            statusBanner = "Imported ${payload.trips.size} trips and " +
                                "${payload.expenses.size} entries.",
                        )
                    },
                    onFailure = { err ->
                        state.copy(statusBanner = err.message ?: "Import failed.")
                    },
                )
            }
        }
    }

    fun generateActiveTripPdf(): File? {
        val state = uiState.value
        val trip = state.activeTrip
        val metrics = state.runwayMetrics
        return if (trip != null && metrics != null) {
            AndroidPdfExporter.generateAuditReportPdf(
                context = getApplication(),
                trip = trip,
                envelopes = state.activeEnvelopes,
                expenses = state.activeExpenses,
                metrics = metrics,
            )
        } else {
            null
        }
    }

    fun setThemePreference(theme: ThemePreference) {
        viewModelScope.launch { preferencesStore.setThemePreference(theme) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { preferencesStore.setDynamicColor(enabled) }
    }

    fun setDebugProPreview(enabled: Boolean) {
        viewModelScope.launch { preferencesStore.setDebugProOverride(enabled) }
    }

    fun purchaseProPlan(activity: Activity, plan: BillingPlan) {
        billingRepository.launchPurchase(activity, plan)
    }

    fun restorePurchases() {
        billingRepository.restorePurchases()
    }

    fun signInGoogle(activity: Activity) {
        viewModelScope.launch {
            cloudSyncRepository.signInWithGoogle(activity)
        }
    }

    fun signOutGoogle() {
        cloudSyncRepository.signOut()
    }

    fun syncToCloud() {
        viewModelScope.launch {
            val trips = uiState.value.trips
            val allEnvs = mutableListOf<CurrencyEnvelope>()
            val allExps = uiState.value.allExpenses
            val envList = database.fxDao().getAllEnvelopesOnce().map { it.toDomain() }
            allEnvs.addAll(envList)
            cloudSyncRepository.syncLedgerSnapshot(trips, allEnvs, allExps)
        }
    }

    fun clearStatusBanner() {
        localView.update { it.copy(statusBanner = null) }
        billingRepository.clearStatusMessage()
    }

    fun showBanner(message: String) {
        localView.update { it.copy(statusBanner = message) }
    }

    override fun onCleared() {
        super.onCleared()
        billingRepository.release()
    }
}
