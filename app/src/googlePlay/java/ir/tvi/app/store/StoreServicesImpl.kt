package ir.tvi.app.store

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.QueryProductDetailsParams
import com.google.android.gms.ads.MobileAds
import ir.tvi.app.BuildConfig
import ir.tvi.app.billing.AdsManager
import ir.tvi.app.billing.BillingManager
import ir.tvi.app.billing.PurchaseResult
import ir.tvi.app.billing.StoreServicesProvider

object StoreServicesImpl : StoreServicesProvider {

    override fun createBillingManager(context: Context): BillingManager = PlayBillingManager(context)

    override val ads: AdsManager = object : AdsManager {
        override fun initialize(context: Context) {
            if (BuildConfig.ADMOB_APP_ID.isNotBlank()) {
                runCatching { MobileAds.initialize(context) }
            }
        }
    }
}

private class PlayBillingManager(context: Context) : BillingManager {
    override val storeName: String = "google_play"
    override val isAvailable: Boolean = true

    private var pendingCallback: ((PurchaseResult) -> Unit)? = null
    private var isConnected = false

    private val billingClient: BillingClient = BillingClient.newBuilder(context.applicationContext)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder().enableOneTimeProducts().build()
        )
        .setListener { billingResult, purchases ->
            val callback = pendingCallback ?: return@setListener
            pendingCallback = null
            when (billingResult.responseCode) {
                BillingClient.BillingResponseCode.OK -> {
                    val first = purchases?.firstOrNull()
                    if (first != null) {
                        callback(
                            PurchaseResult.Success(
                                productId = first.products.firstOrNull().orEmpty(),
                                purchaseToken = first.purchaseToken,
                                orderId = first.orderId
                            )
                        )
                    } else {
                        callback(PurchaseResult.Error("Empty purchase list"))
                    }
                }
                BillingClient.BillingResponseCode.USER_CANCELED -> callback(PurchaseResult.Cancelled)
                else -> callback(PurchaseResult.Error(billingResult.debugMessage))
            }
        }
        .build()

    override fun connect(onConnected: (Boolean) -> Unit) {
        if (isConnected) {
            onConnected(true)
            return
        }
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                isConnected = result.responseCode == BillingClient.BillingResponseCode.OK
                onConnected(isConnected)
            }

            override fun onBillingServiceDisconnected() {
                isConnected = false
            }
        })
    }

    override fun launchPurchase(
        activity: Activity,
        productId: String,
        payload: String,
        onResult: (PurchaseResult) -> Unit
    ) {
        if (!isConnected) {
            onResult(PurchaseResult.Unavailable)
            return
        }
        val product = QueryProductDetailsParams.Product.newBuilder()
            .setProductId(productId)
            .setProductType(BillingClient.ProductType.INAPP)
            .build()
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(listOf(product))
            .build()

        billingClient.queryProductDetailsAsync(params) { result, detailsList ->
            val details = detailsList.firstOrNull()
            if (result.responseCode != BillingClient.BillingResponseCode.OK || details == null) {
                onResult(PurchaseResult.Error(result.debugMessage.ifBlank { "Product not found" }))
                return@queryProductDetailsAsync
            }
            val flowParams = BillingFlowParams.newBuilder()
                .setProductDetailsParamsList(
                    listOf(
                        BillingFlowParams.ProductDetailsParams.newBuilder()
                            .setProductDetails(details)
                            .build()
                    )
                )
                .apply {
                    if (payload.isNotBlank()) setObfuscatedAccountId(payload)
                }
                .build()
            pendingCallback = onResult
            billingClient.launchBillingFlow(activity, flowParams)
        }
    }

    override fun disconnect() {
        billingClient.endConnection()
        isConnected = false
    }
}
