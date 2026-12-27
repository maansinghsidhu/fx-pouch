package com.northfield.fxpouch.domain.export

import com.northfield.fxpouch.domain.model.CurrencyEnvelope
import com.northfield.fxpouch.domain.model.FxBackupPayload
import com.northfield.fxpouch.domain.model.FxExpense
import com.northfield.fxpouch.domain.model.Trip
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.Instant

object LedgerExportImport {
    const val MAX_IMPORT_JSON_CHARS = 2_000_000
    const val MAX_TRIPS = 100
    const val MAX_ENVELOPES = 500
    const val MAX_EXPENSES = 5_000

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun escapeCsvCell(raw: String): String {
        val trimmedStart = raw.trimStart()
        val formulaProtected = if (
            trimmedStart.startsWith("=") ||
            trimmedStart.startsWith("+") ||
            trimmedStart.startsWith("-") ||
            trimmedStart.startsWith("@") ||
            raw.startsWith("\t") ||
            raw.startsWith("\r")
        ) {
            "'$raw"
        } else {
            raw
        }
        val needsQuoting = formulaProtected.contains(',') ||
            formulaProtected.contains('"') ||
            formulaProtected.contains('\n') ||
            formulaProtected.contains('\r')
        return if (needsQuoting) {
            "\"${formulaProtected.replace("\"", "\"\"")}\""
        } else {
            formulaProtected
        }
    }

    fun exportTripCsv(
        trip: Trip,
        envelopes: List<CurrencyEnvelope>,
        expenses: List<FxExpense>,
    ): String {
        val envById = envelopes.associateBy { it.id }
        val sb = StringBuilder()
        sb.appendLine(
            "Trip,HomeCurrency,DateUTC,Merchant,Category,Envelope,Kind,LocalAmount,LocalCurrency," +
                "RateLocalPerHome,HomeEquivalent,AmortizedFeeHome,Note",
        )
        for (expense in expenses.sortedByDescending { it.timestampEpochMs }) {
            val env = envById[expense.envelopeId]
            val dateIso = Instant.ofEpochMilli(expense.timestampEpochMs).toString()
            val row = listOf(
                escapeCsvCell(trip.name),
                escapeCsvCell(trip.homeCurrency),
                escapeCsvCell(dateIso),
                escapeCsvCell(expense.merchant),
                escapeCsvCell(expense.category.name),
                escapeCsvCell(env?.label ?: expense.envelopeId),
                escapeCsvCell(env?.kind?.name ?: "CASH"),
                escapeCsvCell("%.2f".format(expense.localAmount)),
                escapeCsvCell(expense.currencyCode),
                escapeCsvCell("%.4f".format(expense.appliedLocalPerHome)),
                escapeCsvCell("%.2f".format(expense.homeEquivalentAmount)),
                escapeCsvCell("%.2f".format(expense.feeAmortizedHome)),
                escapeCsvCell(expense.note),
            ).joinToString(",")
            sb.appendLine(row)
        }
        return sb.toString()
    }

    fun exportJsonBackup(
        trips: List<Trip>,
        envelopes: List<CurrencyEnvelope>,
        expenses: List<FxExpense>,
        nowMs: Long = System.currentTimeMillis(),
    ): String {
        val payload = FxBackupPayload(
            schemaVersion = 1,
            exportedAtEpochMs = nowMs,
            trips = trips,
            envelopes = envelopes,
            expenses = expenses,
        )
        return json.encodeToString(payload)
    }

    fun parseJsonBackup(rawJson: String): Result<FxBackupPayload> = runCatching {
        require(rawJson.isNotBlank()) { "Backup file is empty." }
        require(rawJson.length <= MAX_IMPORT_JSON_CHARS) {
            "Backup file exceeds maximum supported size of 2 MB."
        }
        val payload = json.decodeFromString<FxBackupPayload>(rawJson)
        require(payload.trips.size <= MAX_TRIPS) { "Too many trips in backup (max $MAX_TRIPS)." }
        require(payload.envelopes.size <= MAX_ENVELOPES) { "Too many envelopes in backup (max $MAX_ENVELOPES)." }
        require(payload.expenses.size <= MAX_EXPENSES) { "Too many expenses in backup (max $MAX_EXPENSES)." }
        require(payload.trips.all { it.id.isNotBlank() && it.name.isNotBlank() }) {
            "Invalid trip record in backup."
        }
        require(payload.envelopes.all { it.id.isNotBlank() && it.midMarketLocalPerHome > 0.0 }) {
            "Invalid currency envelope rate in backup."
        }
        payload
    }
}
