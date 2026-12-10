package ir.tvi.app.store

import android.app.Activity
import android.content.Context
import ir.tvi.app.billing.AdsManager
import ir.tvi.app.billing.BillingManager
import ir.tvi.app.billing.PurchaseResult
import ir.tvi.app.billing.StoreServicesProvider

object StoreServicesImpl : StoreServicesProvider {

    override fun createBillingManager(context: Context): BillingManager = object : BillingManager {
        override val storeName: String = "direct"
        override val isAvailable: Boolean = false

        override fun connect(onConnected: (Boolean) -> Unit) = onConnected(false)

        override fun launchPurchase(
            activity: Activity,
            productId: String,
            payload: String,
            onResult: (PurchaseResult) -> Unit
        ) {
            onResult(PurchaseResult.Unavailable)
        }

        override fun disconnect() = Unit
    }

    override val ads: AdsManager = object : AdsManager {
        override fun initialize(context: Context) = Unit
    }
}
