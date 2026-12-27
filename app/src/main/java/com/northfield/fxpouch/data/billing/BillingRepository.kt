package com.northfield.fxpouch.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.northfield.fxpouch.data.local.PreferencesStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class BillingPlan(
    val productId: String,
    val productType: String,
    val fallbackPrice: String,
) {
    MONTHLY(
        productId = "fxpouch_pro_monthly",
        productType = BillingClient.ProductType.SUBS,
        fallbackPrice = "$3.99 / mo",
    ),
    YEARLY(
        productId = "fxpouch_pro_yearly",
        productType = BillingClient.ProductType.SUBS,
        fallbackPrice = "$24.99 / yr",
    ),
    LIFETIME(
        productId = "fxpouch_pro_lifetime",
        productType = BillingClient.ProductType.INAPP,
        fallbackPrice = "$49.99",
    ),
}

enum class BillingConnectionStatus {
    IDLE,
    CONNECTING,
    READY,
    UNAVAILABLE,
}

data class BillingUiState(
    val connectionStatus: BillingConnectionStatus = BillingConnectionStatus.IDLE,
    val isPlayEntitled: Boolean = false,
    val hasPendingPurchase: Boolean = false,
    val activeProductId: String? = null,
    val formattedPrices: Map<String, String> = BillingPlan.entries.associate {
        it.productId to it.fallbackPrice
    },
    val statusMessage: String? = null,
)

class BillingRepository(
    context: Context,
    private val preferencesStore: PreferencesStore,
) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _state = MutableStateFlow(BillingUiState())
    val state: StateFlow<BillingUiState> = _state.asStateFlow()

    private val cachedDetails = mutableMapOf<String, ProductDetails>()

    private val purchasesUpdatedListener = PurchasesUpdatedListener { result, purchases ->
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                handlePurchases(purchases.orEmpty(), notifyIfEmpty = false)
            }

            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.update { it.copy(statusMessage = "Purchase cancelled.") }
            }

            else -> {
                _state.update {
                    it.copy(statusMessage = result.debugMessage.ifBlank { "Billing unavailable offline." })
                }
            }
        }
    }

    private var billingClient: BillingClient? = null

    private fun ensureClient(): BillingClient? {
        billingClient?.let { return it }
        return runCatching {
            val pendingParams = PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build()
            BillingClient.newBuilder(appContext)
                .setListener(purchasesUpdatedListener)
                .enablePendingPurchases(pendingParams)
                .build()
                .also { billingClient = it }
        }.getOrNull()
    }

    fun connectAndReconcile() {
        val client = ensureClient()
        if (client == null) {
            _state.update {
                it.copy(
                    connectionStatus = BillingConnectionStatus.UNAVAILABLE,
                    statusMessage = "Google Play Billing unavailable in this environment.",
                )
            }
            return
        }
        if (client.isReady) {
            queryCatalogAndPurchases(client)
            return
        }
        _state.update { it.copy(connectionStatus = BillingConnectionStatus.CONNECTING) }
        client.startConnection(
            object : BillingClientStateListener {
                override fun onBillingSetupFinished(billingResult: BillingResult) {
                    if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                        _state.update { it.copy(connectionStatus = BillingConnectionStatus.READY) }
                        queryCatalogAndPurchases(client)
                    } else {
                        _state.update {
                            it.copy(
                                connectionStatus = BillingConnectionStatus.UNAVAILABLE,
                                statusMessage = billingResult.debugMessage,
                            )
                        }
                    }
                }

                override fun onBillingServiceDisconnected() {
                    _state.update { it.copy(connectionStatus = BillingConnectionStatus.IDLE) }
                }
            },
        )
    }

    fun restorePurchases() {
        val client = ensureClient()
        if (client == null || !client.isReady) {
            connectAndReconcile()
            return
        }
        reconcileActivePurchases(client, notifyIfEmpty = true)
    }

    fun launchPurchase(activity: Activity, plan: BillingPlan) {
        val client = ensureClient()
        if (client == null || !client.isReady) {
            _state.update {
                it.copy(
                    statusMessage = "Google Play Store connection unavailable. " +
                        "Use Debug Pro Preview for offline testing.",
                )
            }
            connectAndReconcile()
            return
        }
        val details = cachedDetails[plan.productId]
        if (details == null) {
            _state.update {
                it.copy(statusMessage = "Store catalog still syncing or unavailable in this build.")
            }
            queryCatalogAndPurchases(client)
            return
        }
        val flowParams = buildBillingFlowParams(plan, details)
        if (flowParams == null) {
            _state.update { it.copy(statusMessage = "Subscription offer not yet active on Play Console.") }
        } else {
            client.launchBillingFlow(activity, flowParams)
        }
    }

    private fun buildBillingFlowParams(plan: BillingPlan, details: ProductDetails): BillingFlowParams? {
        val builder = BillingFlowParams.ProductDetailsParams.newBuilder().setProductDetails(details)
        if (plan.productType == BillingClient.ProductType.SUBS) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken.isNullOrBlank()) return null
            builder.setOfferToken(offerToken)
        }
        return BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(builder.build()))
            .build()
    }

    fun clearStatusMessage() {
        _state.update { it.copy(statusMessage = null) }
    }

    private fun queryCatalogAndPurchases(client: BillingClient) {
        queryProductsByType(client, BillingClient.ProductType.SUBS)
        queryProductsByType(client, BillingClient.ProductType.INAPP)
        reconcileActivePurchases(client, notifyIfEmpty = false)
    }

    private fun queryProductsByType(client: BillingClient, productType: String) {
        val products = BillingPlan.entries
            .filter { it.productType == productType }
            .map { plan ->
                QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(plan.productId)
                    .setProductType(productType)
                    .build()
            }
        if (products.isEmpty()) return
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(products)
            .build()
        client.queryProductDetailsAsync(params) { result, queryProductDetailsResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                val fetched = queryProductDetailsResult.productDetailsList
                val priceUpdates = mutableMapOf<String, String>()
                for (details in fetched) {
                    cachedDetails[details.productId] = details
                    val priceText = if (details.productType == BillingClient.ProductType.SUBS) {
                        details.subscriptionOfferDetails
                            ?.firstOrNull()
                            ?.pricingPhases
                            ?.pricingPhaseList
                            ?.firstOrNull()
                            ?.formattedPrice
                    } else {
                        details.oneTimePurchaseOfferDetails?.formattedPrice
                    }
                    if (!priceText.isNullOrBlank()) {
                        priceUpdates[details.productId] = priceText
                    }
                }
                if (priceUpdates.isNotEmpty()) {
                    _state.update { current ->
                        current.copy(formattedPrices = current.formattedPrices + priceUpdates)
                    }
                }
            }
        }
    }

    private fun reconcileActivePurchases(client: BillingClient, notifyIfEmpty: Boolean) {
        val collected = mutableListOf<Purchase>()
        val subsParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        client.queryPurchasesAsync(subsParams) { subsResult, subsPurchases ->
            if (subsResult.responseCode == BillingClient.BillingResponseCode.OK) {
                collected.addAll(subsPurchases)
            }
            val inappParams = QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
            client.queryPurchasesAsync(inappParams) { inappResult, inappPurchases ->
                if (inappResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    collected.addAll(inappPurchases)
                }
                handlePurchases(collected, notifyIfEmpty = notifyIfEmpty)
            }
        }
    }

    internal fun handlePurchases(purchases: List<Purchase>, notifyIfEmpty: Boolean) {
        val validIds = BillingPlan.entries.map { it.productId }.toSet()
        var entitled = false
        var pending = false
        var activeId: String? = null

        for (purchase in purchases) {
            val matchingProduct = purchase.products.firstOrNull { it in validIds } ?: continue
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    entitled = true
                    activeId = matchingProduct
                    if (!purchase.isAcknowledged) {
                        acknowledgePurchase(purchase.purchaseToken)
                    }
                }

                Purchase.PurchaseState.PENDING -> {
                    pending = true
                }
            }
        }

        scope.launch {
            preferencesStore.setPlayEntitledPro(entitled)
        }
        _state.update {
            it.copy(
                isPlayEntitled = entitled,
                hasPendingPurchase = pending,
                activeProductId = activeId,
                statusMessage = when {
                    entitled && notifyIfEmpty -> "FXPouch Pro restored."
                    pending -> "Purchase pending confirmation."
                    notifyIfEmpty -> "No active Play purchases found for this account."
                    else -> it.statusMessage
                },
            )
        }
    }

    private fun acknowledgePurchase(purchaseToken: String) {
        val client = billingClient ?: return
        if (!client.isReady) return
        val params = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchaseToken)
            .build()
        client.acknowledgePurchase(params) { /* reconciled on next query */ }
    }

    fun release() {
        billingClient?.endConnection()
        billingClient = null
    }
}
