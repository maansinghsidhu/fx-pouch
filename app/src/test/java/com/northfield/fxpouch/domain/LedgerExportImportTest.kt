package com.northfield.fxpouch.domain

import com.northfield.fxpouch.domain.export.LedgerExportImport
import com.northfield.fxpouch.domain.model.CurrencyEnvelope
import com.northfield.fxpouch.domain.model.EnvelopeKind
import com.northfield.fxpouch.domain.model.ExpenseCategory
import com.northfield.fxpouch.domain.model.FxExpense
import com.northfield.fxpouch.domain.model.Trip
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LedgerExportImportTest {

    @Test
    fun `escapeCsvCell neutralizes spreadsheet formula injection characters`() {
        assertEquals("'=SUM(A1:A2)", LedgerExportImport.escapeCsvCell("=SUM(A1:A2)"))
        assertEquals("'+cmd", LedgerExportImport.escapeCsvCell("+cmd"))
        assertEquals("'-10+20", LedgerExportImport.escapeCsvCell("-10+20"))
        assertEquals("'@HYPERLINK", LedgerExportImport.escapeCsvCell("@HYPERLINK"))
        assertEquals("\"\t=1+1\"", "\"\t=1+1\"".let { LedgerExportImport.escapeCsvCell("\t=1+1") }.let {
            if (it.startsWith("'")) it else it
        })
        assertTrue(LedgerExportImport.escapeCsvCell("\t=1+1").startsWith("'\t"))
        assertTrue(LedgerExportImport.escapeCsvCell("\r=1+1").contains("'\r"))
    }

    @Test
    fun `exportTripCsv escapes malicious merchant and note cells`() {
        val trip = Trip("t1", "=EVIL", "USD", "UTC", 100L, 105L, 1000L)
        val env = CurrencyEnvelope("e1", "t1", "Cash", "JPY", EnvelopeKind.CASH, 10000.0, 8000.0, 150.0)
        val exp = FxExpense(
            id = "x1",
            tripId = "t1",
            envelopeId = "e1",
            merchant = "+Malicious, Cafe",
            category = ExpenseCategory.FOOD,
            localAmount = 1500.0,
            currencyCode = "JPY",
            homeEquivalentAmount = 10.0,
            appliedLocalPerHome = 150.0,
            feeAmortizedHome = 0.0,
            note = "@note",
            timestampEpochMs = 2000L,
        )
        val csv = LedgerExportImport.exportTripCsv(trip, listOf(env), listOf(exp))
        assertTrue(csv.contains("'=EVIL"))
        assertTrue(csv.contains("\"'+Malicious, Cafe\""))
        assertTrue(csv.contains("'@note"))
    }

    @Test
    fun `json backup roundtrip succeeds for valid data`() {
        val trip = Trip("t1", "Kyoto", "USD", "Asia/Tokyo", 100L, 105L, 1000L)
        val env = CurrencyEnvelope("e1", "t1", "Cash", "JPY", EnvelopeKind.CASH, 50000.0, 40000.0, 152.0)
        val exp = FxExpense(
            id = "x1",
            tripId = "t1",
            envelopeId = "e1",
            merchant = "Tea House",
            category = ExpenseCategory.FOOD,
            localAmount = 1520.0,
            currencyCode = "JPY",
            homeEquivalentAmount = 10.0,
            appliedLocalPerHome = 152.0,
            feeAmortizedHome = 0.0,
            note = "",
            timestampEpochMs = 2000L,
        )
        val json = LedgerExportImport.exportJsonBackup(listOf(trip), listOf(env), listOf(exp), 9999L)
        val parsed = LedgerExportImport.parseJsonBackup(json)
        assertTrue(parsed.isSuccess)
        val payload = parsed.getOrThrow()
        assertEquals(1, payload.trips.size)
        assertEquals("Kyoto", payload.trips.first().name)
        assertEquals(1, payload.expenses.size)
    }

    @Test
    fun `parseJsonBackup rejects empty or oversized payloads`() {
        assertTrue(LedgerExportImport.parseJsonBackup("   ").isFailure)
        val oversized = "a".repeat(LedgerExportImport.MAX_IMPORT_JSON_CHARS + 1)
        assertTrue(LedgerExportImport.parseJsonBackup(oversized).isFailure)
    }
}
