package com.northfield.fxpouch.data.repository

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import androidx.glance.appwidget.updateAll
import com.northfield.fxpouch.data.local.AtmExchangeEntity
import com.northfield.fxpouch.data.local.CurrencyEnvelopeEntity
import com.northfield.fxpouch.data.local.FxDao
import com.northfield.fxpouch.data.local.FxExpenseEntity
import com.northfield.fxpouch.data.local.PreferencesStore
import com.northfield.fxpouch.data.local.TripEntity
import com.northfield.fxpouch.domain.engine.FxLedgerEngine
import com.northfield.fxpouch.domain.export.LedgerExportImport
import com.northfield.fxpouch.domain.model.AtmExchangeEvent
import com.northfield.fxpouch.domain.model.CurrencyCatalog
import com.northfield.fxpouch.domain.model.CurrencyEnvelope
import com.northfield.fxpouch.domain.model.EnvelopeKind
import com.northfield.fxpouch.domain.model.ExpenseCategory
import com.northfield.fxpouch.domain.model.FxBackupPayload
import com.northfield.fxpouch.domain.model.FxExpense
import com.northfield.fxpouch.domain.model.Trip
import com.northfield.fxpouch.platform.widget.FxPouchGlanceWidget
import com.northfield.fxpouch.platform.widget.FxPouchWidgetReceiver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

class FxPouchRepository(
    private val context: Context,
    private val dao: FxDao,
    private val preferencesStore: PreferencesStore,
    private val clock: Clock = Clock.systemDefaultZone(),
) {
    val tripsFlow: Flow<List<Trip>> = dao.observeTrips().map { list -> list.map { it.toDomain() } }
    val allEnvelopesFlow: Flow<List<CurrencyEnvelope>> =
        dao.observeAllEnvelopes().map { list -> list.map { it.toDomain() } }
    val allExpensesFlow: Flow<List<FxExpense>> =
        dao.observeAllExpenses().map { list -> list.map { it.toDomain() } }

    fun observeEnvelopesForTrip(tripId: String): Flow<List<CurrencyEnvelope>> =
        dao.observeEnvelopesForTrip(tripId).map { list -> list.map { it.toDomain() } }

    fun observeExpensesForTrip(tripId: String): Flow<List<FxExpense>> =
        dao.observeExpensesForTrip(tripId).map { list -> list.map { it.toDomain() } }

    suspend fun createTripWithInitialEnvelope(
        name: String,
        homeCurrency: String,
        localCurrency: String,
        initialLocalBudget: Double,
        envelopeKind: EnvelopeKind,
        durationDays: Int,
        timezoneId: String = ZoneId.systemDefault().id,
    ): Trip = withContext(Dispatchers.IO) {
        val nowMs = clock.millis()
        val startDay = LocalDate.now(clock).toEpochDay()
        val endDay = startDay + durationDays.coerceAtLeast(1) - 1
        val tripId = "trip-${UUID.randomUUID().toString().take(8)}"
        val trip = Trip(
            id = tripId,
            name = name.trim().ifBlank { "International Trip" },
            homeCurrency = homeCurrency.uppercase(),
            timezoneId = timezoneId,
            startEpochDay = startDay,
            endEpochDay = endDay,
            createdAtEpochMs = nowMs,
        )
        dao.upsertTrip(TripEntity.fromDomain(trip))

        val midRate = CurrencyCatalog.estimateRate(trip.homeCurrency, localCurrency)
        val envelope = CurrencyEnvelope(
            id = "env-${UUID.randomUUID().toString().take(8)}",
            tripId = tripId,
            label = if (envelopeKind == EnvelopeKind.CASH) {
                "${localCurrency.uppercase()} Cash Pouch"
            } else {
                "${localCurrency.uppercase()} Card Envelope"
            },
            currencyCode = localCurrency.uppercase(),
            kind = envelopeKind,
            initialLocalAmount = initialLocalBudget.coerceAtLeast(0.0),
            remainingLocalAmount = initialLocalBudget.coerceAtLeast(0.0),
            midMarketLocalPerHome = midRate,
            updatedAtEpochMs = nowMs,
        )
        dao.upsertEnvelope(CurrencyEnvelopeEntity.fromDomain(envelope))
        preferencesStore.setActiveTripId(tripId)
        refreshWidgetSnapshotForTrip(tripId)
        trip
    }

    suspend fun addEnvelope(
        tripId: String,
        label: String,
        currencyCode: String,
        kind: EnvelopeKind,
        initialLocalAmount: Double,
        midMarketLocalPerHome: Double,
        customRateOverride: Double? = null,
    ): CurrencyEnvelope = withContext(Dispatchers.IO) {
        val nowMs = clock.millis()
        val env = CurrencyEnvelope(
            id = "env-${UUID.randomUUID().toString().take(8)}",
            tripId = tripId,
            label = label.trim().ifBlank { "${currencyCode.uppercase()} ${kind.name}" },
            currencyCode = currencyCode.uppercase(),
            kind = kind,
            initialLocalAmount = initialLocalAmount.coerceAtLeast(0.0),
            remainingLocalAmount = initialLocalAmount.coerceAtLeast(0.0),
            midMarketLocalPerHome = midMarketLocalPerHome.coerceAtLeast(0.0001),
            customRateOverride = customRateOverride?.takeIf { it > 0.0 },
            updatedAtEpochMs = nowMs,
        )
        dao.upsertEnvelope(CurrencyEnvelopeEntity.fromDomain(env))
        refreshWidgetSnapshotForTrip(tripId)
        env
    }

    suspend fun updateEnvelopeRateOverride(
        envelopeId: String,
        midMarketRate: Double,
        customBoothOverride: Double?,
    ) = withContext(Dispatchers.IO) {
        val existing = dao.getEnvelopeById(envelopeId)?.toDomain() ?: return@withContext
        val updated = existing.copy(
            midMarketLocalPerHome = midMarketRate.coerceAtLeast(0.0001),
            customRateOverride = customBoothOverride?.takeIf { it > 0.0 },
            updatedAtEpochMs = clock.millis(),
        )
        dao.upsertEnvelope(CurrencyEnvelopeEntity.fromDomain(updated))
        refreshWidgetSnapshotForTrip(existing.tripId)
    }

    suspend fun logExpense(
        tripId: String,
        envelopeId: String,
        merchant: String,
        category: ExpenseCategory,
        localAmount: Double,
        note: String = "",
        isDccWarned: Boolean = false,
    ): FxExpense? = withContext(Dispatchers.IO) {
        val envelope = dao.getEnvelopeById(envelopeId)?.toDomain() ?: return@withContext null
        val safeLocal = localAmount.coerceAtLeast(0.01)
        val effectiveRate = envelope.effectiveLocalPerHome
        val homeEquivalent = FxLedgerEngine.localToHome(safeLocal, effectiveRate)
        val midHome = FxLedgerEngine.localToHome(safeLocal, envelope.midMarketLocalPerHome)
        val amortizedFeeHome = (homeEquivalent - midHome).coerceAtLeast(0.0)

        val nowMs = clock.millis()
        val expense = FxExpense(
            id = "exp-${UUID.randomUUID().toString().take(8)}",
            tripId = tripId,
            envelopeId = envelope.id,
            merchant = merchant.trim().ifBlank { category.name },
            category = category,
            localAmount = FxLedgerEngine.roundMoney(safeLocal, 2),
            currencyCode = envelope.currencyCode,
            homeEquivalentAmount = homeEquivalent,
            appliedLocalPerHome = effectiveRate,
            feeAmortizedHome = FxLedgerEngine.roundMoney(amortizedFeeHome, 2),
            note = note.trim(),
            timestampEpochMs = nowMs,
            isDccWarned = isDccWarned,
        )
        val updatedEnvelope = envelope.copy(
            remainingLocalAmount = (envelope.remainingLocalAmount - safeLocal).coerceAtLeast(0.0),
            updatedAtEpochMs = nowMs,
        )
        dao.upsertExpense(FxExpenseEntity.fromDomain(expense))
        dao.upsertEnvelope(CurrencyEnvelopeEntity.fromDomain(updatedEnvelope))
        refreshWidgetSnapshotForTrip(tripId)
        expense
    }

    suspend fun logAtmWithdrawal(
        tripId: String,
        sourceCardEnvelopeId: String?,
        targetCashEnvelopeId: String,
        withdrawnLocal: Double,
        bankRateLocalPerHome: Double,
        atmFlatFeeHome: Double,
        atmPercentFee: Double,
    ): AtmExchangeEvent? = withContext(Dispatchers.IO) {
        val cashEnv = dao.getEnvelopeById(targetCashEnvelopeId)?.toDomain() ?: return@withContext null
        val (effectiveRate, totalHomeCost) = FxLedgerEngine.computeAtmAmortizedRate(
            withdrawnLocal = withdrawnLocal,
            bankRateLocalPerHome = bankRateLocalPerHome,
            atmFlatFeeHome = atmFlatFeeHome,
            atmPercentFee = atmPercentFee,
        )
        val blendedRate = FxLedgerEngine.blendCashEnvelopeRate(
            existingRemainingLocal = cashEnv.remainingLocalAmount,
            existingEffectiveRate = cashEnv.effectiveLocalPerHome,
            addedLocal = withdrawnLocal,
            addedEffectiveRate = effectiveRate,
        )
        val nowMs = clock.millis()
        val updatedCash = cashEnv.copy(
            initialLocalAmount = cashEnv.initialLocalAmount + withdrawnLocal,
            remainingLocalAmount = cashEnv.remainingLocalAmount + withdrawnLocal,
            customRateOverride = blendedRate,
            atmFlatFeeHome = cashEnv.atmFlatFeeHome + atmFlatFeeHome,
            atmPercentFee = atmPercentFee,
            updatedAtEpochMs = nowMs,
        )
        dao.upsertEnvelope(CurrencyEnvelopeEntity.fromDomain(updatedCash))

        if (!sourceCardEnvelopeId.isNullOrBlank()) {
            val cardEnv = dao.getEnvelopeById(sourceCardEnvelopeId)?.toDomain()
            if (cardEnv != null) {
                val deductedCardLocal = FxLedgerEngine.homeToLocal(totalHomeCost, cardEnv.effectiveLocalPerHome)
                dao.upsertEnvelope(
                    CurrencyEnvelopeEntity.fromDomain(
                        cardEnv.copy(
                            remainingLocalAmount = (cardEnv.remainingLocalAmount - deductedCardLocal)
                                .coerceAtLeast(0.0),
                            updatedAtEpochMs = nowMs,
                        ),
                    ),
                )
            }
        }

        val event = AtmExchangeEvent(
            id = "atm-${UUID.randomUUID().toString().take(8)}",
            tripId = tripId,
            sourceCardEnvelopeId = sourceCardEnvelopeId,
            targetCashEnvelopeId = targetCashEnvelopeId,
            withdrawnLocalAmount = FxLedgerEngine.roundMoney(withdrawnLocal, 2),
            bankRateLocalPerHome = FxLedgerEngine.roundMoney(bankRateLocalPerHome, 4),
            atmFlatFeeHome = FxLedgerEngine.roundMoney(atmFlatFeeHome, 2),
            atmPercentFee = FxLedgerEngine.roundMoney(atmPercentFee, 2),
            effectiveLocalPerHome = effectiveRate,
            totalHomeCost = totalHomeCost,
            timestampEpochMs = nowMs,
        )
        dao.upsertAtmEvent(AtmExchangeEntity.fromDomain(event))
        refreshWidgetSnapshotForTrip(tripId)
        event
    }

    suspend fun deleteExpense(expense: FxExpense) = withContext(Dispatchers.IO) {
        dao.deleteExpense(expense.id)
        val env = dao.getEnvelopeById(expense.envelopeId)?.toDomain()
        if (env != null) {
            dao.upsertEnvelope(
                CurrencyEnvelopeEntity.fromDomain(
                    env.copy(
                        remainingLocalAmount = env.remainingLocalAmount + expense.localAmount,
                        updatedAtEpochMs = clock.millis(),
                    ),
                ),
            )
        }
        refreshWidgetSnapshotForTrip(expense.tripId)
    }

    suspend fun deleteTrip(tripId: String) = withContext(Dispatchers.IO) {
        dao.deleteTrip(tripId)
        val remaining = dao.getAllTripsOnce()
        preferencesStore.setActiveTripId(remaining.firstOrNull()?.id)
        remaining.firstOrNull()?.let { refreshWidgetSnapshotForTrip(it.id) }
    }

    suspend fun exportAllBackupJson(): String = withContext(Dispatchers.IO) {
        val trips = dao.getAllTripsOnce().map { it.toDomain() }
        val envs = dao.getAllEnvelopesOnce().map { it.toDomain() }
        val exps = dao.getAllExpensesOnce().map { it.toDomain() }
        LedgerExportImport.exportJsonBackup(trips, envs, exps, clock.millis())
    }

    suspend fun importBackupJson(rawJson: String): Result<FxBackupPayload> = withContext(Dispatchers.IO) {
        LedgerExportImport.parseJsonBackup(rawJson).onSuccess { payload ->
            dao.upsertTrips(payload.trips.map { TripEntity.fromDomain(it) })
            dao.upsertEnvelopes(payload.envelopes.map { CurrencyEnvelopeEntity.fromDomain(it) })
            dao.upsertExpenses(payload.expenses.map { FxExpenseEntity.fromDomain(it) })
            payload.trips.firstOrNull()?.let { trip ->
                preferencesStore.setActiveTripId(trip.id)
                refreshWidgetSnapshotForTrip(trip.id)
            }
        }
    }

    suspend fun refreshWidgetSnapshotForTrip(tripId: String) = withContext(Dispatchers.IO) {
        val trips = dao.getAllTripsOnce().map { it.toDomain() }
        val trip = trips.firstOrNull { it.id == tripId } ?: trips.firstOrNull() ?: return@withContext
        val envs = dao.getAllEnvelopesOnce().map { it.toDomain() }.filter { it.tripId == trip.id }
        val exps = dao.getAllExpensesOnce().map { it.toDomain() }.filter { it.tripId == trip.id }
        val metrics = FxLedgerEngine.computeTripRunway(trip, envs, exps, clock = clock)
        preferencesStore.updateWidgetSnapshot(
            tripName = trip.name,
            allowanceLocal = metrics.todayAllowanceLocal,
            currencyCode = metrics.primaryLocalCurrency,
            runwayDays = metrics.runwayDays,
            midRate = metrics.primaryLocalPerHome,
            homeCurrency = trip.homeCurrency,
            remainingDays = metrics.remainingDays,
        )
        runCatching {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, FxPouchWidgetReceiver::class.java),
            )
            if (ids.isNotEmpty()) {
                withTimeoutOrNull(500L) {
                    FxPouchGlanceWidget().updateAll(context)
                }
            }
        }
    }
}
