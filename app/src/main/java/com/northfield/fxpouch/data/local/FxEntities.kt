package com.northfield.fxpouch.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.northfield.fxpouch.domain.model.AtmExchangeEvent
import com.northfield.fxpouch.domain.model.CurrencyEnvelope
import com.northfield.fxpouch.domain.model.EnvelopeKind
import com.northfield.fxpouch.domain.model.ExpenseCategory
import com.northfield.fxpouch.domain.model.FxExpense
import com.northfield.fxpouch.domain.model.Trip

@Entity(tableName = "trips")
data class TripEntity(
    @PrimaryKey val id: String,
    val name: String,
    val homeCurrency: String,
    val timezoneId: String,
    val startEpochDay: Long,
    val endEpochDay: Long,
    val createdAtEpochMs: Long,
    val archived: Boolean,
) {
    fun toDomain(): Trip = Trip(
        id = id,
        name = name,
        homeCurrency = homeCurrency,
        timezoneId = timezoneId,
        startEpochDay = startEpochDay,
        endEpochDay = endEpochDay,
        createdAtEpochMs = createdAtEpochMs,
        archived = archived,
    )

    companion object {
        fun fromDomain(trip: Trip): TripEntity = TripEntity(
            id = trip.id,
            name = trip.name,
            homeCurrency = trip.homeCurrency,
            timezoneId = trip.timezoneId,
            startEpochDay = trip.startEpochDay,
            endEpochDay = trip.endEpochDay,
            createdAtEpochMs = trip.createdAtEpochMs,
            archived = trip.archived,
        )
    }
}

@Entity(
    tableName = "currency_envelopes",
    foreignKeys = [
        ForeignKey(
            entity = TripEntity::class,
            parentColumns = ["id"],
            childColumns = ["tripId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("tripId")],
)
data class CurrencyEnvelopeEntity(
    @PrimaryKey val id: String,
    val tripId: String,
    val label: String,
    val currencyCode: String,
    val kind: String,
    val initialLocalAmount: Double,
    val remainingLocalAmount: Double,
    val midMarketLocalPerHome: Double,
    val customRateOverride: Double?,
    val atmFlatFeeHome: Double,
    val atmPercentFee: Double,
    val updatedAtEpochMs: Long,
) {
    fun toDomain(): CurrencyEnvelope = CurrencyEnvelope(
        id = id,
        tripId = tripId,
        label = label,
        currencyCode = currencyCode,
        kind = runCatching { EnvelopeKind.valueOf(kind) }.getOrDefault(EnvelopeKind.CASH),
        initialLocalAmount = initialLocalAmount,
        remainingLocalAmount = remainingLocalAmount,
        midMarketLocalPerHome = midMarketLocalPerHome,
        customRateOverride = customRateOverride,
        atmFlatFeeHome = atmFlatFeeHome,
        atmPercentFee = atmPercentFee,
        updatedAtEpochMs = updatedAtEpochMs,
    )

    companion object {
        fun fromDomain(env: CurrencyEnvelope): CurrencyEnvelopeEntity = CurrencyEnvelopeEntity(
            id = env.id,
            tripId = env.tripId,
            label = env.label,
            currencyCode = env.currencyCode,
            kind = env.kind.name,
            initialLocalAmount = env.initialLocalAmount,
            remainingLocalAmount = env.remainingLocalAmount,
            midMarketLocalPerHome = env.midMarketLocalPerHome,
            customRateOverride = env.customRateOverride,
            atmFlatFeeHome = env.atmFlatFeeHome,
            atmPercentFee = env.atmPercentFee,
            updatedAtEpochMs = env.updatedAtEpochMs,
        )
    }
}

@Entity(
    tableName = "trip_expenses",
    foreignKeys = [
        ForeignKey(
            entity = TripEntity::class,
            parentColumns = ["id"],
            childColumns = ["tripId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = CurrencyEnvelopeEntity::class,
            parentColumns = ["id"],
            childColumns = ["envelopeId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("tripId"), Index("envelopeId")],
)
data class FxExpenseEntity(
    @PrimaryKey val id: String,
    val tripId: String,
    val envelopeId: String,
    val merchant: String,
    val category: String,
    val localAmount: Double,
    val currencyCode: String,
    val homeEquivalentAmount: Double,
    val appliedLocalPerHome: Double,
    val feeAmortizedHome: Double,
    val note: String,
    val timestampEpochMs: Long,
    val isDccWarned: Boolean,
) {
    fun toDomain(): FxExpense = FxExpense(
        id = id,
        tripId = tripId,
        envelopeId = envelopeId,
        merchant = merchant,
        category = runCatching { ExpenseCategory.valueOf(category) }.getOrDefault(ExpenseCategory.OTHER),
        localAmount = localAmount,
        currencyCode = currencyCode,
        homeEquivalentAmount = homeEquivalentAmount,
        appliedLocalPerHome = appliedLocalPerHome,
        feeAmortizedHome = feeAmortizedHome,
        note = note,
        timestampEpochMs = timestampEpochMs,
        isDccWarned = isDccWarned,
    )

    companion object {
        fun fromDomain(expense: FxExpense): FxExpenseEntity = FxExpenseEntity(
            id = expense.id,
            tripId = expense.tripId,
            envelopeId = expense.envelopeId,
            merchant = expense.merchant,
            category = expense.category.name,
            localAmount = expense.localAmount,
            currencyCode = expense.currencyCode,
            homeEquivalentAmount = expense.homeEquivalentAmount,
            appliedLocalPerHome = expense.appliedLocalPerHome,
            feeAmortizedHome = expense.feeAmortizedHome,
            note = expense.note,
            timestampEpochMs = expense.timestampEpochMs,
            isDccWarned = expense.isDccWarned,
        )
    }
}

@Entity(
    tableName = "atm_exchange_events",
    foreignKeys = [
        ForeignKey(
            entity = TripEntity::class,
            parentColumns = ["id"],
            childColumns = ["tripId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("tripId")],
)
data class AtmExchangeEntity(
    @PrimaryKey val id: String,
    val tripId: String,
    val sourceCardEnvelopeId: String?,
    val targetCashEnvelopeId: String,
    val withdrawnLocalAmount: Double,
    val bankRateLocalPerHome: Double,
    val atmFlatFeeHome: Double,
    val atmPercentFee: Double,
    val effectiveLocalPerHome: Double,
    val totalHomeCost: Double,
    val timestampEpochMs: Long,
) {
    fun toDomain(): AtmExchangeEvent = AtmExchangeEvent(
        id = id,
        tripId = tripId,
        sourceCardEnvelopeId = sourceCardEnvelopeId,
        targetCashEnvelopeId = targetCashEnvelopeId,
        withdrawnLocalAmount = withdrawnLocalAmount,
        bankRateLocalPerHome = bankRateLocalPerHome,
        atmFlatFeeHome = atmFlatFeeHome,
        atmPercentFee = atmPercentFee,
        effectiveLocalPerHome = effectiveLocalPerHome,
        totalHomeCost = totalHomeCost,
        timestampEpochMs = timestampEpochMs,
    )

    companion object {
        fun fromDomain(event: AtmExchangeEvent): AtmExchangeEntity = AtmExchangeEntity(
            id = event.id,
            tripId = event.tripId,
            sourceCardEnvelopeId = event.sourceCardEnvelopeId,
            targetCashEnvelopeId = event.targetCashEnvelopeId,
            withdrawnLocalAmount = event.withdrawnLocalAmount,
            bankRateLocalPerHome = event.bankRateLocalPerHome,
            atmFlatFeeHome = event.atmFlatFeeHome,
            atmPercentFee = event.atmPercentFee,
            effectiveLocalPerHome = event.effectiveLocalPerHome,
            totalHomeCost = event.totalHomeCost,
            timestampEpochMs = event.timestampEpochMs,
        )
    }
}
