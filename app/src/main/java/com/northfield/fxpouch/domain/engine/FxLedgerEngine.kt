package com.northfield.fxpouch.domain.engine

import com.northfield.fxpouch.domain.model.CurrencyEnvelope
import com.northfield.fxpouch.domain.model.DccEvaluation
import com.northfield.fxpouch.domain.model.ExpenseCategory
import com.northfield.fxpouch.domain.model.FxExpense
import com.northfield.fxpouch.domain.model.Trip
import com.northfield.fxpouch.domain.model.TripRunwayMetrics
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import kotlin.math.max

object FxLedgerEngine {

    fun roundMoney(value: Double, decimals: Int = 2): Double {
        if (value.isNaN() || value.isInfinite()) return 0.0
        return BigDecimal.valueOf(value).setScale(decimals, RoundingMode.HALF_UP).toDouble()
    }

    fun localToHome(localAmount: Double, localPerHomeRate: Double): Double {
        val safeRate = localPerHomeRate.coerceAtLeast(0.0001)
        return roundMoney(localAmount.coerceAtLeast(0.0) / safeRate, 2)
    }

    fun homeToLocal(homeAmount: Double, localPerHomeRate: Double): Double {
        val safeRate = localPerHomeRate.coerceAtLeast(0.0001)
        return roundMoney(homeAmount.coerceAtLeast(0.0) * safeRate, 2)
    }

    fun computeAtmAmortizedRate(
        withdrawnLocal: Double,
        bankRateLocalPerHome: Double,
        atmFlatFeeHome: Double,
        atmPercentFee: Double,
    ): Pair<Double, Double> {
        val safeLocal = withdrawnLocal.coerceAtLeast(0.01)
        val safeRate = bankRateLocalPerHome.coerceAtLeast(0.0001)
        val safeFlat = atmFlatFeeHome.coerceAtLeast(0.0)
        val safePct = atmPercentFee.coerceAtLeast(0.0)

        val baseHomeCost = safeLocal / safeRate
        val totalHomeCost = baseHomeCost * (1.0 + safePct / 100.0) + safeFlat
        val effectiveLocalPerHome = if (totalHomeCost > 0.0) safeLocal / totalHomeCost else safeRate
        return roundMoney(effectiveLocalPerHome, 6) to roundMoney(totalHomeCost, 2)
    }

    fun blendCashEnvelopeRate(
        existingRemainingLocal: Double,
        existingEffectiveRate: Double,
        addedLocal: Double,
        addedEffectiveRate: Double,
    ): Double {
        val safeOldLocal = existingRemainingLocal.coerceAtLeast(0.0)
        val safeNewLocal = addedLocal.coerceAtLeast(0.0)
        if (safeOldLocal + safeNewLocal <= 0.0) return addedEffectiveRate.coerceAtLeast(0.0001)
        val oldHome = if (safeOldLocal > 0.0) safeOldLocal / existingEffectiveRate.coerceAtLeast(0.0001) else 0.0
        val newHome = if (safeNewLocal > 0.0) safeNewLocal / addedEffectiveRate.coerceAtLeast(0.0001) else 0.0
        val totalHome = oldHome + newHome
        return if (totalHome > 0.0) {
            roundMoney((safeOldLocal + safeNewLocal) / totalHome, 6)
        } else {
            addedEffectiveRate.coerceAtLeast(0.0001)
        }
    }

    fun evaluateDcc(
        localBillAmount: Double,
        midMarketLocalPerHome: Double,
        dccOfferedHomeAmount: Double,
        cardFxFeePercent: Double = 0.0,
    ): DccEvaluation {
        val safeLocal = localBillAmount.coerceAtLeast(0.0)
        val safeMidRate = midMarketLocalPerHome.coerceAtLeast(0.0001)
        val safeOffered = dccOfferedHomeAmount.coerceAtLeast(0.0)
        val safeFeePct = cardFxFeePercent.coerceIn(0.0, 25.0)

        val trueMidHome = safeLocal / safeMidRate
        val cardWithBankFee = trueMidHome * (1.0 + safeFeePct / 100.0)
        val markupPct = if (trueMidHome > 0.0) {
            ((safeOffered - trueMidHome) / trueMidHome) * 100.0
        } else {
            0.0
        }
        val hiddenLoss = safeOffered - cardWithBankFee
        val shouldPayLocal = hiddenLoss > 0.01

        return DccEvaluation(
            localBillAmount = roundMoney(safeLocal, 2),
            midMarketLocalPerHome = roundMoney(safeMidRate, 4),
            dccOfferedHomeAmount = roundMoney(safeOffered, 2),
            cardFxFeePercent = roundMoney(safeFeePct, 2),
            trueMidMarketHome = roundMoney(trueMidHome, 2),
            cardWithBankFeeHome = roundMoney(cardWithBankFee, 2),
            dccMarkupPercent = roundMoney(markupPct, 2),
            dccHiddenCostHome = roundMoney(hiddenLoss, 2),
            shouldPayLocal = shouldPayLocal,
        )
    }

    fun computeTripRunway(
        trip: Trip,
        envelopes: List<CurrencyEnvelope>,
        expenses: List<FxExpense>,
        activeEnvelopeId: String? = null,
        clock: Clock = Clock.systemDefaultZone(),
    ): TripRunwayMetrics {
        val zone = runCatching { ZoneId.of(trip.timezoneId) }.getOrElse { ZoneId.systemDefault() }
        val todayEpochDay = Instant.now(clock).atZone(zone).toLocalDate().toEpochDay()

        val totalDays = max(1, (trip.endEpochDay - trip.startEpochDay + 1).toInt())
        val elapsedDays = when {
            todayEpochDay < trip.startEpochDay -> 1
            todayEpochDay > trip.endEpochDay -> totalDays
            else -> max(1, (todayEpochDay - trip.startEpochDay + 1).toInt())
        }
        val remainingDays = when {
            todayEpochDay > trip.endEpochDay -> 1
            todayEpochDay < trip.startEpochDay -> totalDays
            else -> max(1, (trip.endEpochDay - todayEpochDay + 1).toInt())
        }

        val totalBudgetHome = envelopes.sumOf {
            it.initialLocalAmount.coerceAtLeast(0.0) / it.effectiveLocalPerHome
        }
        val totalRemainingHome = envelopes.sumOf {
            it.remainingLocalAmount.coerceAtLeast(0.0) / it.effectiveLocalPerHome
        }
        val totalSpentHome = expenses.sumOf { it.homeEquivalentAmount.coerceAtLeast(0.0) }
        val totalFeesHome = expenses.sumOf { it.feeAmortizedHome.coerceAtLeast(0.0) }

        val avgDailyBurnHome = totalSpentHome / elapsedDays.toDouble()
        val runwayDays = if (avgDailyBurnHome > 0.01) {
            totalRemainingHome / avgDailyBurnHome
        } else {
            remainingDays.toDouble()
        }

        val primaryEnvelope = envelopes.firstOrNull { it.id == activeEnvelopeId } ?: envelopes.firstOrNull()
        val primaryCode = primaryEnvelope?.currencyCode ?: trip.homeCurrency
        val primaryRate = primaryEnvelope?.effectiveLocalPerHome ?: 1.0

        val todayAllowanceHome = totalRemainingHome / remainingDays.toDouble()
        val todayAllowanceLocal = todayAllowanceHome * primaryRate

        return TripRunwayMetrics(
            totalBudgetHome = roundMoney(totalBudgetHome, 2),
            totalRemainingHome = roundMoney(totalRemainingHome, 2),
            totalSpentHome = roundMoney(totalSpentHome, 2),
            totalFeesHome = roundMoney(totalFeesHome, 2),
            elapsedDays = elapsedDays,
            remainingDays = remainingDays,
            avgDailyBurnHome = roundMoney(avgDailyBurnHome, 2),
            runwayDays = roundMoney(runwayDays, 1),
            todayAllowanceHome = roundMoney(todayAllowanceHome, 2),
            todayAllowanceLocal = roundMoney(todayAllowanceLocal, 2),
            primaryLocalCurrency = primaryCode,
            primaryLocalPerHome = roundMoney(primaryRate, 4),
        )
    }

    fun categoryBreakdownHome(expenses: List<FxExpense>): Map<ExpenseCategory, Double> {
        val grouped = linkedMapOf<ExpenseCategory, Double>()
        for (cat in ExpenseCategory.entries) {
            val total = expenses.filter { it.category == cat }.sumOf { it.homeEquivalentAmount }
            if (total > 0.0) {
                grouped[cat] = roundMoney(total, 2)
            }
        }
        return grouped
    }

    fun estimateFeeSavingsFromLocalPay(expenses: List<FxExpense>): Double {
        val avoided = expenses.filter { !it.isDccWarned }.sumOf { it.homeEquivalentAmount * 0.045 }
        return roundMoney(avoided, 2)
    }
}
