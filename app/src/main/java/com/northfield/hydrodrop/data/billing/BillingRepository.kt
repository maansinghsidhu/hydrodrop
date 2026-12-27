package com.northfield.hydrodrop.data.billing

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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class ProPlan(
    val productId: String,
    val isSubscription: Boolean,
) {
    MONTHLY("hydrodrop_pro_monthly", true),
    YEARLY("hydrodrop_pro_yearly", true),
    LIFETIME("hydrodrop_pro_lifetime", false),
}

data class BillingUiState(
    val isStoreConnected: Boolean = false,
    val subsUnlocked: Boolean = false,
    val lifetimeUnlocked: Boolean = false,
    val pendingPurchase: Boolean = false,
    val activePlanLabel: String? = null,
    val products: Map<String, ProductDetails> = emptyMap(),
    val statusMessage: String? = null,
) {
    val isBillingProUnlocked: Boolean
        get() = subsUnlocked || lifetimeUnlocked
}

class BillingRepository(context: Context) : PurchasesUpdatedListener {

    private val _state = MutableStateFlow(BillingUiState())
    val state: StateFlow<BillingUiState> = _state.asStateFlow()

    private val pendingParams = PendingPurchasesParams.newBuilder()
        .enableOneTimeProducts()
        .enablePrepaidPlans()
        .build()

    private val billingClient: BillingClient = BillingClient.newBuilder(context.applicationContext)
        .setListener(this)
        .enablePendingPurchases(pendingParams)
        .build()

    fun connectAndRefresh() {
        if (billingClient.isReady) {
            queryAllProducts()
            reconcileActivePurchases()
            return
        }
        billingClient.startConnection(
            object : BillingClientStateListener {
                override fun onBillingSetupFinished(result: BillingResult) {
                    if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                        _state.update { it.copy(isStoreConnected = true, statusMessage = null) }
                        queryAllProducts()
                        reconcileActivePurchases()
                    } else {
                        _state.update { it.copy(isStoreConnected = false) }
                    }
                }

                override fun onBillingServiceDisconnected() {
                    _state.update { it.copy(isStoreConnected = false) }
                }
            },
        )
    }

    fun reconcileOnResume() {
        if (billingClient.isReady) {
            reconcileActivePurchases()
        } else {
            connectAndRefresh()
        }
    }

    fun launchPurchase(activity: Activity, plan: ProPlan): Boolean {
        val details = _state.value.products[plan.productId]
        val offerToken = if (plan.isSubscription) {
            details?.subscriptionOfferDetails?.firstOrNull()?.offerToken
        } else {
            null
        }
        val canLaunch = details != null && (!plan.isSubscription || offerToken != null)
        if (!canLaunch) return false

        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details!!)
        if (offerToken != null) {
            productParamsBuilder.setOfferToken(offerToken)
        }
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()
        return billingClient.launchBillingFlow(activity, flowParams)
            .responseCode == BillingClient.BillingResponseCode.OK
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: MutableList<Purchase>?) {
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                handlePurchasesList(purchases.orEmpty(), isSubs = true, preserveOther = true)
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.update { it.copy(statusMessage = null) }
            }
            else -> {
                _state.update { it.copy(statusMessage = result.debugMessage.takeIf { m -> m.isNotBlank() }) }
            }
        }
    }

    private fun queryAllProducts() {
        queryProductsForType(
            productIds = listOf(ProPlan.MONTHLY.productId, ProPlan.YEARLY.productId),
            productType = BillingClient.ProductType.SUBS,
        )
        queryProductsForType(
            productIds = listOf(ProPlan.LIFETIME.productId),
            productType = BillingClient.ProductType.INAPP,
        )
    }

    private fun queryProductsForType(productIds: List<String>, productType: String) {
        val items = productIds.map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(productType)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(items)
            .build()
        billingClient.queryProductDetailsAsync(params) { billingResult, queryResult ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                val map = queryResult.productDetailsList.associateBy { it.productId }
                _state.update { prev -> prev.copy(products = prev.products + map) }
            }
        }
    }

    private fun reconcileActivePurchases() {
        val subsParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        billingClient.queryPurchasesAsync(subsParams) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                handlePurchasesList(purchases, isSubs = true, preserveOther = true)
            }
        }
        val inappParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()
        billingClient.queryPurchasesAsync(inappParams) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                handlePurchasesList(purchases, isSubs = false, preserveOther = true)
            }
        }
    }

    private fun handlePurchasesList(
        purchases: List<Purchase>,
        isSubs: Boolean,
        preserveOther: Boolean,
    ) {
        var subsOwned = preserveOther && !isSubs && _state.value.subsUnlocked
        var lifetimeOwned = preserveOther && isSubs && _state.value.lifetimeUnlocked
        var pending = false
        var label: String? = _state.value.activePlanLabel

        purchases.forEach { purchase ->
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PENDING -> pending = true
                Purchase.PurchaseState.PURCHASED -> {
                    acknowledgeIfNeeded(purchase)
                    val detected = classifyPurchasedPlan(purchase)
                    if (detected.first) lifetimeOwned = true
                    if (detected.second) subsOwned = true
                    label = detected.third ?: label
                }
            }
        }

        _state.update {
            it.copy(
                subsUnlocked = subsOwned,
                lifetimeUnlocked = lifetimeOwned,
                pendingPurchase = pending,
                activePlanLabel = if (subsOwned || lifetimeOwned) label else null,
            )
        }
    }

    private fun classifyPurchasedPlan(purchase: Purchase): Triple<Boolean, Boolean, String?> {
        val hasLifetime = ProPlan.LIFETIME.productId in purchase.products
        val hasYearly = ProPlan.YEARLY.productId in purchase.products
        val hasMonthly = ProPlan.MONTHLY.productId in purchase.products
        val label = when {
            hasLifetime -> ProPlan.LIFETIME.productId
            hasYearly -> ProPlan.YEARLY.productId
            hasMonthly -> ProPlan.MONTHLY.productId
            else -> null
        }
        return Triple(hasLifetime, hasYearly || hasMonthly, label)
    }

    private fun acknowledgeIfNeeded(purchase: Purchase) {
        if (!purchase.isAcknowledged) {
            val params = AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(purchase.purchaseToken)
                .build()
            billingClient.acknowledgePurchase(params) { }
        }
    }

    fun release() {
        if (billingClient.isReady) {
            billingClient.endConnection()
        }
    }
}
