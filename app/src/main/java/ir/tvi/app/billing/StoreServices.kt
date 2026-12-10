package ir.tvi.app.billing

import android.app.Activity
import android.content.Context

sealed interface PurchaseResult {
    data class Success(
        val productId: String,
        val purchaseToken: String,
        val orderId: String? = null
    ) : PurchaseResult

    data object Cancelled : PurchaseResult
    data class Error(val message: String) : PurchaseResult
    data object Unavailable : PurchaseResult
}

interface BillingManager {
    val storeName: String
    val isAvailable: Boolean

    fun connect(onConnected: (Boolean) -> Unit = {})
    fun launchPurchase(
        activity: Activity,
        productId: String,
        payload: String = "",
        onResult: (PurchaseResult) -> Unit
    )
    fun disconnect()
}

interface AdsManager {
    fun initialize(context: Context)
}

interface StoreServicesProvider {
    fun createBillingManager(context: Context): BillingManager
    val ads: AdsManager
}
