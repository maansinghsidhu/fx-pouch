package com.northfield.fxpouch.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class EnvelopeKind {
    CASH,
    CARD,
}

@Serializable
enum class ExpenseCategory {
    FOOD,
    TRANSIT,
    LODGING,
    ACTIVITIES,
    SHOPPING,
    ATM_FEE,
    OTHER,
}

@Serializable
data class Trip(
    val id: String,
    val name: String,
    val homeCurrency: String,
    val timezoneId: String,
    val startEpochDay: Long,
    val endEpochDay: Long,
    val createdAtEpochMs: Long,
    val archived: Boolean = false,
)

@Serializable
data class CurrencyEnvelope(
    val id: String,
    val tripId: String,
    val label: String,
    val currencyCode: String,
    val kind: EnvelopeKind,
    val initialLocalAmount: Double,
    val remainingLocalAmount: Double,
    val midMarketLocalPerHome: Double,
    val customRateOverride: Double? = null,
    val atmFlatFeeHome: Double = 0.0,
    val atmPercentFee: Double = 0.0,
    val updatedAtEpochMs: Long = 0L,
) {
    val effectiveLocalPerHome: Double
        get() = customRateOverride?.takeIf { it > 0.0 } ?: midMarketLocalPerHome.coerceAtLeast(0.0001)
}

@Serializable
data class FxExpense(
    val id: String,
    val tripId: String,
    val envelopeId: String,
    val merchant: String,
    val category: ExpenseCategory,
    val localAmount: Double,
    val currencyCode: String,
    val homeEquivalentAmount: Double,
    val appliedLocalPerHome: Double,
    val feeAmortizedHome: Double = 0.0,
    val note: String = "",
    val timestampEpochMs: Long,
    val isDccWarned: Boolean = false,
)

@Serializable
data class AtmExchangeEvent(
    val id: String,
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
)

data class DccEvaluation(
    val localBillAmount: Double,
    val midMarketLocalPerHome: Double,
    val dccOfferedHomeAmount: Double,
    val cardFxFeePercent: Double,
    val trueMidMarketHome: Double,
    val cardWithBankFeeHome: Double,
    val dccMarkupPercent: Double,
    val dccHiddenCostHome: Double,
    val shouldPayLocal: Boolean,
)

data class TripRunwayMetrics(
    val totalBudgetHome: Double,
    val totalRemainingHome: Double,
    val totalSpentHome: Double,
    val totalFeesHome: Double,
    val elapsedDays: Int,
    val remainingDays: Int,
    val avgDailyBurnHome: Double,
    val runwayDays: Double,
    val todayAllowanceHome: Double,
    val todayAllowanceLocal: Double,
    val primaryLocalCurrency: String,
    val primaryLocalPerHome: Double,
)

@Serializable
data class ReceiptExtractionResult(
    val merchant: String,
    val currencyCode: String,
    val totalLocalAmount: Double,
    val taxOrTipLocal: Double = 0.0,
    val atmFeeLocal: Double = 0.0,
    val category: ExpenseCategory = ExpenseCategory.FOOD,
    val confidenceLabel: String = "Preview",
    val usedLiveAi: Boolean = false,
)

data class CurrencyInfo(
    val code: String,
    val symbol: String,
    val displayName: String,
    val defaultPerUsd: Double,
)

object CurrencyCatalog {
    val supported: List<CurrencyInfo> = listOf(
        CurrencyInfo("USD", "$", "US Dollar", 1.0),
        CurrencyInfo("EUR", "€", "Euro", 0.92),
        CurrencyInfo("GBP", "£", "British Pound", 0.79),
        CurrencyInfo("JPY", "¥", "Japanese Yen", 152.40),
        CurrencyInfo("CAD", "C$", "Canadian Dollar", 1.38),
        CurrencyInfo("AUD", "A$", "Australian Dollar", 1.53),
        CurrencyInfo("CHF", "CHF", "Swiss Franc", 0.88),
        CurrencyInfo("MXN", "MX$", "Mexican Peso", 19.85),
        CurrencyInfo("THB", "฿", "Thai Baht", 34.60),
        CurrencyInfo("KRW", "₩", "South Korean Won", 1385.0),
        CurrencyInfo("INR", "₹", "Indian Rupee", 84.40),
        CurrencyInfo("SGD", "S$", "Singapore Dollar", 1.33),
        CurrencyInfo("TRY", "₺", "Turkish Lira", 34.25),
        CurrencyInfo("IDR", "Rp", "Indonesian Rupiah", 15750.0),
        CurrencyInfo("BRL", "R$", "Brazilian Real", 5.72),
        CurrencyInfo("VND", "₫", "Vietnamese Dong", 25300.0),
        CurrencyInfo("NOK", "kr", "Norwegian Krone", 10.95),
        CurrencyInfo("SEK", "kr", "Swedish Krona", 10.65),
        CurrencyInfo("PLN", "zł", "Polish Zloty", 4.02),
        CurrencyInfo("CZK", "Kč", "Czech Koruna", 23.40),
    )

    private val byCode = supported.associateBy { it.code }

    fun find(code: String): CurrencyInfo =
        byCode[code.uppercase()] ?: CurrencyInfo(code.uppercase(), code.uppercase(), code.uppercase(), 1.0)

    fun symbolFor(code: String): String = find(code).symbol

    fun estimateRate(homeCode: String, localCode: String): Double {
        val homePerUsd = find(homeCode).defaultPerUsd.coerceAtLeast(0.0001)
        val localPerUsd = find(localCode).defaultPerUsd.coerceAtLeast(0.0001)
        return localPerUsd / homePerUsd
    }
}

@Serializable
data class FxBackupPayload(
    val schemaVersion: Int = 1,
    val exportedAtEpochMs: Long,
    val trips: List<Trip>,
    val envelopes: List<CurrencyEnvelope>,
    val expenses: List<FxExpense>,
)
