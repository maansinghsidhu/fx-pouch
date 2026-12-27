package com.northfield.fxpouch.data.export

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.northfield.fxpouch.domain.model.CurrencyEnvelope
import com.northfield.fxpouch.domain.model.FxExpense
import com.northfield.fxpouch.domain.model.Trip
import com.northfield.fxpouch.domain.model.TripRunwayMetrics
import java.io.File
import java.io.FileOutputStream
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object AndroidPdfExporter {

    fun generateAuditReportPdf(
        context: Context,
        trip: Trip,
        envelopes: List<CurrencyEnvelope>,
        expenses: List<FxExpense>,
        metrics: TripRunwayMetrics,
    ): File {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeName = trip.name.replace(Regex("[^A-Za-z0-9_-]"), "_").take(32)
        val outFile = File(exportDir, "fxpouch_${safeName}_audit.pdf")

        val doc = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
        var canvas = page.canvas

        val headerPaint = Paint().apply {
            color = Color.parseColor("#0F766E")
            style = Paint.Style.FILL
        }
        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 20f
            isFakeBoldText = true
            isAntiAlias = true
        }
        val subTitlePaint = Paint().apply {
            color = Color.parseColor("#CCFBF1")
            textSize = 11f
            isAntiAlias = true
        }
        val sectionPaint = Paint().apply {
            color = Color.parseColor("#181613")
            textSize = 14f
            isFakeBoldText = true
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.parseColor("#38332C")
            textSize = 10.5f
            isAntiAlias = true
        }
        val dividerPaint = Paint().apply {
            color = Color.parseColor("#CFC7B8")
            strokeWidth = 1f
        }

        drawHeader(canvas, pageWidth, headerPaint, titlePaint, subTitlePaint, trip)

        var y = 116f
        canvas.drawText("Executive FX & Runway Summary", 36f, y, sectionPaint)
        y += 20f
        canvas.drawText(
            "Total Spent: %.2f %s   |   Remaining: %.2f %s   |   Amortized Fees: %.2f %s".format(
                metrics.totalSpentHome,
                trip.homeCurrency,
                metrics.totalRemainingHome,
                trip.homeCurrency,
                metrics.totalFeesHome,
                trip.homeCurrency,
            ),
            36f,
            y,
            bodyPaint,
        )
        y += 18f
        canvas.drawText(
            "Daily Burn: %.2f %s/day   |   Runway: %.1f days   |   Envelopes: %d".format(
                metrics.avgDailyBurnHome,
                trip.homeCurrency,
                metrics.runwayDays,
                envelopes.size,
            ),
            36f,
            y,
            bodyPaint,
        )
        y += 24f
        canvas.drawLine(36f, y, pageWidth - 36f, y, dividerPaint)
        y += 24f

        canvas.drawText("Itemized Multi-Currency Ledger (${expenses.size} entries)", 36f, y, sectionPaint)
        y += 20f

        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
            .withZone(runCatching { ZoneId.of(trip.timezoneId) }.getOrElse { ZoneId.systemDefault() })

        for (expense in expenses.sortedByDescending { it.timestampEpochMs }) {
            if (y > pageHeight - 56f) {
                doc.finishPage(page)
                pageNum++
                page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                canvas = page.canvas
                y = 48f
            }
            val dateStr = formatter.format(Instant.ofEpochMilli(expense.timestampEpochMs))
            val line = "$dateStr  |  ${expense.merchant.take(24)} (${expense.category.name})  |  " +
                "%.2f %s @ %.2f  =  %.2f %s".format(
                    expense.localAmount,
                    expense.currencyCode,
                    expense.appliedLocalPerHome,
                    expense.homeEquivalentAmount,
                    trip.homeCurrency,
                )
            canvas.drawText(line, 36f, y, bodyPaint)
            y += 16f
        }

        doc.finishPage(page)
        FileOutputStream(outFile).use { stream ->
            doc.writeTo(stream)
        }
        doc.close()
        return outFile
    }

    private fun drawHeader(
        canvas: Canvas,
        pageWidth: Int,
        headerPaint: Paint,
        titlePaint: Paint,
        subTitlePaint: Paint,
        trip: Trip,
    ) {
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), 86f, headerPaint)
        canvas.drawText("FXPouch — Expense & FX Audit Report", 36f, 40f, titlePaint)
        canvas.drawText(
            "Trip: ${trip.name}   |   Home Currency: ${trip.homeCurrency}   |   TZ: ${trip.timezoneId}",
            36f,
            64f,
            subTitlePaint,
        )
    }
}
