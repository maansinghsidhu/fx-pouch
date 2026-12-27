package com.northfield.fxpouch.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.android.billingclient.api.Purchase
import com.northfield.fxpouch.data.ai.ReceiptOcrRepository
import com.northfield.fxpouch.data.billing.BillingPlan
import com.northfield.fxpouch.data.billing.BillingRepository
import com.northfield.fxpouch.data.local.PreferencesStore
import com.northfield.fxpouch.data.sync.CloudSyncRepository
import com.northfield.fxpouch.domain.model.ExpenseCategory
import kotlinx.coroutines.test.runTest
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BillingAndCloudFallbackTest {

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    @Test
    fun `receipt ocr parses gemini json and offline foreign slip deterministically`() = runTest {
        val repo = ReceiptOcrRepository(context)
        assertFalse(repo.isLiveFirebaseAvailable())

        val jsonPayload = JSONObject()
            .put("merchant", "Cafe de Flore")
            .put("currencyCode", "EUR")
            .put("totalLocalAmount", 18.4)
            .put("taxOrTipLocal", 2.1)
            .put("atmFeeLocal", 0)
            .put("category", "FOOD")
            .toString()
        val parsed = repo.parseGeminiJson(
            rawResponse = "```json\n$jsonPayload\n```",
            fallbackCurrencyCode = "USD",
            usedLiveAi = true,
        )
        assertEquals("Cafe de Flore", parsed.merchant)
        assertEquals("EUR", parsed.currencyCode)
        assertEquals(18.4, parsed.totalLocalAmount, 0.01)
        assertEquals(ExpenseCategory.FOOD, parsed.category)
        assertTrue(parsed.usedLiveAi)

        val offline = repo.extractFromReceiptText(
            rawText = "SEVEN BANK ATM WITHDRAW\nJPY 20000\nFEE 220",
            fallbackCurrencyCode = "USD",
        )
        assertEquals("JPY", offline.currencyCode)
        assertEquals(20000.0, offline.totalLocalAmount, 0.01)
        assertEquals(ExpenseCategory.ATM_FEE, offline.category)
        assertFalse(offline.usedLiveAi)
    }

    @Test
    fun `cloud sync degrades cleanly when firebase is not provisioned`() = runTest {
        val prefs = PreferencesStore(context)
        val cloud = CloudSyncRepository(context, prefs)
        assertFalse(cloud.isFirebaseInitialized())
        val syncResult = cloud.syncLedgerSnapshot(emptyList(), emptyList(), emptyList())
        assertTrue(syncResult.isFailure)
    }

    @Test
    fun `billing repository handles pending and purchased states safely`() {
        val prefs = PreferencesStore(context)
        val billing = BillingRepository(context, prefs)

        val pendingJson = JSONObject()
            .put("productId", BillingPlan.YEARLY.productId)
            .put("purchaseState", 4)
            .put("acknowledged", false)
            .put("purchaseToken", "tok-pend")
            .toString()
        billing.handlePurchases(listOf(Purchase(pendingJson, "sig")), notifyIfEmpty = false)
        assertFalse(billing.state.value.isPlayEntitled)
        assertTrue(billing.state.value.hasPendingPurchase)

        val boughtJson = JSONObject()
            .put("productId", BillingPlan.LIFETIME.productId)
            .put("purchaseState", 1)
            .put("acknowledged", true)
            .put("purchaseToken", "tok-ok")
            .toString()
        billing.handlePurchases(listOf(Purchase(boughtJson, "sig")), notifyIfEmpty = true)
        assertTrue(billing.state.value.isPlayEntitled)
        assertEquals(BillingPlan.LIFETIME.productId, billing.state.value.activeProductId)
    }
}
