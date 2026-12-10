package ir.tvi.app.store

import android.app.Activity
import android.content.Context
import ir.myket.billingclient.IabHelper
import ir.tvi.app.BuildConfig
import ir.tvi.app.billing.AdsManager
import ir.tvi.app.billing.BillingManager
import ir.tvi.app.billing.PurchaseResult
import ir.tvi.app.billing.StoreServicesProvider

object StoreServicesImpl : StoreServicesProvider {

    override fun createBillingManager(context: Context): BillingManager = MyketBillingManager(context)

    override val ads: AdsManager = object : AdsManager {
        override fun initialize(context: Context) = Unit
    }
}

private class MyketBillingManager(context: Context) : BillingManager {
    override val storeName: String = "myket"
    private val rsaKey = BuildConfig.MYKET_RSA_KEY.trim()
    override val isAvailable: Boolean get() = rsaKey.isNotEmpty()

    private val helper: IabHelper? = if (rsaKey.isNotEmpty()) {
        IabHelper(context.applicationContext, rsaKey)
    } else {
        null
    }

    private var isSetupDone = false

    override fun connect(onConnected: (Boolean) -> Unit) {
        val client = helper ?: run {
            onConnected(false)
            return
        }
        client.startSetup { result ->
            isSetupDone = result.isSuccess
            onConnected(isSetupDone)
        }
    }

    override fun launchPurchase(
        activity: Activity,
        productId: String,
        payload: String,
        onResult: (PurchaseResult) -> Unit
    ) {
        val client = helper
        if (client == null || !isSetupDone) {
            onResult(PurchaseResult.Unavailable)
            return
        }
        client.launchPurchaseFlow(
            activity,
            productId,
            { result, purchase ->
                when {
                    result.isSuccess && purchase != null -> {
                        onResult(
                            PurchaseResult.Success(
                                productId = purchase.sku,
                                purchaseToken = purchase.token,
                                orderId = purchase.orderId
                            )
                        )
                    }
                    result.response == IabHelper.IABHELPER_USER_CANCELLED -> {
                        onResult(PurchaseResult.Cancelled)
                    }
                    else -> {
                        onResult(PurchaseResult.Error(result.message ?: "Myket purchase failed"))
                    }
                }
            },
            payload
        )
    }

    override fun disconnect() {
        runCatching { helper?.dispose() }
        isSetupDone = false
    }
}
