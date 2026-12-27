package com.northfield.fxpouch.domain

import com.northfield.fxpouch.domain.engine.FxLedgerEngine
import com.northfield.fxpouch.domain.model.CurrencyEnvelope
import com.northfield.fxpouch.domain.model.EnvelopeKind
import com.northfield.fxpouch.domain.model.ExpenseCategory
import com.northfield.fxpouch.domain.model.FxExpense
import com.northfield.fxpouch.domain.model.Trip
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class FxLedgerEngineTest {

    @Test
    fun `computeAtmAmortizedRate incorporates flat and percent fees accurately`() {
        val (effectiveRate, totalHome) = FxLedgerEngine.computeAtmAmortizedRate(
            withdrawnLocal = 20000.0,
            bankRateLocalPerHome = 150.0,
            atmFlatFeeHome = 5.0,
            atmPercentFee = 2.0,
        )
        // Base = 20000 / 150 = 133.3333; +2% = 136.0; +5 = 141.00
        assertEquals(141.00, totalHome, 0.01)
        assertEquals(20000.0 / 141.0, effectiveRate, 0.001)
    }

    @Test
    fun `blendCashEnvelopeRate preserves exact combined home cost basis`() {
        val blended = FxLedgerEngine.blendCashEnvelopeRate(
            existingRemainingLocal = 15000.0,
            existingEffectiveRate = 150.0, // $100 home basis
            addedLocal = 14000.0,
            addedEffectiveRate = 140.0, // $100 home basis
        )
        // Total local = 29000, total home = 200 => 145.0
        assertEquals(145.0, blended, 0.001)
    }

    @Test
    fun `evaluateDcc flags inflated terminal conversion as PAY_LOCAL`() {
        val eval = FxLedgerEngine.evaluateDcc(
            localBillAmount = 15240.0,
            midMarketLocalPerHome = 152.40,
            dccOfferedHomeAmount = 108.50,
            cardFxFeePercent = 1.0,
        )
        assertEquals(100.0, eval.trueMidMarketHome, 0.01)
        assertEquals(101.0, eval.cardWithBankFeeHome, 0.01)
        assertEquals(8.5, eval.dccMarkupPercent, 0.01)
        assertEquals(7.5, eval.dccHiddenCostHome, 0.01)
        assertTrue(eval.shouldPayLocal)
    }

    @Test
    fun `evaluateDcc marks fair or discounted rate as safe`() {
        val eval = FxLedgerEngine.evaluateDcc(
            localBillAmount = 15240.0,
            midMarketLocalPerHome = 152.40,
            dccOfferedHomeAmount = 101.00,
            cardFxFeePercent = 2.0,
        )
        assertFalse(eval.shouldPayLocal)
    }

    @Test
    fun `computeTripRunway respects trip timezone and calculates daily allowance`() {
        val zone = ZoneId.of("Asia/Tokyo")
        // 2026-06-10T18:00:00Z is 2026-06-11T03:00:00+09:00 in Tokyo
        val fixedClock = Clock.fixed(Instant.parse("2026-06-10T18:00:00Z"), zone)
        val tokyoDay = LocalDate.of(2026, 6, 11).toEpochDay()
        val trip = Trip(
            id = "t1",
            name = "Tokyo",
            homeCurrency = "USD",
            timezoneId = "Asia/Tokyo",
            startEpochDay = tokyoDay - 1, // Day 2 of trip
            endEpochDay = tokyoDay + 3, // 3 days remaining + today = 4 days remaining
            createdAtEpochMs = 0L,
        )
        val envelopes = listOf(
            CurrencyEnvelope(
                id = "e1",
                tripId = "t1",
                label = "Cash",
                currencyCode = "JPY",
                kind = EnvelopeKind.CASH,
                initialLocalAmount = 120000.0,
                remainingLocalAmount = 90000.0,
                midMarketLocalPerHome = 150.0,
            ),
        )
        val expenses = listOf(
            FxExpense(
                id = "x1",
                tripId = "t1",
                envelopeId = "e1",
                merchant = "Train",
                category = ExpenseCategory.TRANSIT,
                localAmount = 30000.0,
                currencyCode = "JPY",
                homeEquivalentAmount = 200.0,
                appliedLocalPerHome = 150.0,
                feeAmortizedHome = 2.5,
                timestampEpochMs = 0L,
            ),
        )

        val metrics = FxLedgerEngine.computeTripRunway(trip, envelopes, expenses, clock = fixedClock)
        assertEquals(2, metrics.elapsedDays)
        assertEquals(4, metrics.remainingDays)
        assertEquals(600.0, metrics.totalRemainingHome, 0.01)
        assertEquals(100.0, metrics.avgDailyBurnHome, 0.01)
        assertEquals(6.0, metrics.runwayDays, 0.1)
        assertEquals(150.0, metrics.todayAllowanceHome, 0.01)
        assertEquals(22500.0, metrics.todayAllowanceLocal, 0.01)
        assertEquals(2.5, metrics.totalFeesHome, 0.01)
    }

    @Test
    fun `categoryBreakdownHome groups totals correctly`() {
        val expenses = listOf(
            FxExpense("1", "t", "e", "Ramen", ExpenseCategory.FOOD, 1500.0, "JPY", 10.0, 150.0, 0.0, "", 1L),
            FxExpense("2", "t", "e", "Sushi", ExpenseCategory.FOOD, 3000.0, "JPY", 20.0, 150.0, 0.0, "", 2L),
            FxExpense("3", "t", "e", "Metro", ExpenseCategory.TRANSIT, 750.0, "JPY", 5.0, 150.0, 0.0, "", 3L),
        )
        val map = FxLedgerEngine.categoryBreakdownHome(expenses)
        assertEquals(30.0, map[ExpenseCategory.FOOD] ?: 0.0, 0.01)
        assertEquals(5.0, map[ExpenseCategory.TRANSIT] ?: 0.0, 0.01)
        assertFalse(map.containsKey(ExpenseCategory.LODGING))
    }
}
