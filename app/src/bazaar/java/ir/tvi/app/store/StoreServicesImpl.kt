package ir.tvi.app.store

import android.app.Activity
import android.content.Context
import androidx.activity.ComponentActivity
import ir.cafebazaar.poolakey.Connection
import ir.cafebazaar.poolakey.ConnectionState
import ir.cafebazaar.poolakey.Payment
import ir.cafebazaar.poolakey.config.PaymentConfiguration
import ir.cafebazaar.poolakey.config.SecurityCheck
import ir.cafebazaar.poolakey.request.PurchaseRequest
import ir.tvi.app.BuildConfig
import ir.tvi.app.billing.AdsManager
import ir.tvi.app.billing.BillingManager
import ir.tvi.app.billing.PurchaseResult
import ir.tvi.app.billing.StoreServicesProvider

object StoreServicesImpl : StoreServicesProvider {

    override fun createBillingManager(context: Context): BillingManager = BazaarBillingManager(context)

    override val ads: AdsManager = object : AdsManager {
        override fun initialize(context: Context) = Unit
    }
}

private class BazaarBillingManager(context: Context) : BillingManager {
    override val storeName: String = "bazaar"
    private val rsaKey = BuildConfig.BAZAAR_RSA_KEY.trim()
    override val isAvailable: Boolean get() = rsaKey.isNotEmpty()

    private val payment: Payment? = if (rsaKey.isNotEmpty()) {
        val config = PaymentConfiguration(
            localSecurityCheck = SecurityCheck.Enable(rsaPublicKey = rsaKey)
        )
        Payment(context = context.applicationContext, config = config)
    } else {
        null
    }

    private var connection: Connection? = null

    override fun connect(onConnected: (Boolean) -> Unit) {
        val client = payment ?: run {
            onConnected(false)
            return
        }
        connection = client.connect {
            connectionSucceed { onConnected(true) }
            connectionFailed { onConnected(false) }
            disconnected { onConnected(false) }
        }
    }

    override fun launchPurchase(
        activity: Activity,
        productId: String,
        payload: String,
        onResult: (PurchaseResult) -> Unit
    ) {
        val client = payment
        val componentActivity = activity as? ComponentActivity
        if (client == null || componentActivity == null || connection?.getState() != ConnectionState.Connected) {
            onResult(PurchaseResult.Unavailable)
            return
        }
        val request = PurchaseRequest(
            productId = productId,
            payload = payload
        )
        client.purchaseProduct(
            registry = componentActivity.activityResultRegistry,
            request = request
        ) {
            purchaseSucceed { entity ->
                onResult(
                    PurchaseResult.Success(
                        productId = entity.productId,
                        purchaseToken = entity.purchaseToken,
                        orderId = entity.orderId
                    )
                )
            }
            purchaseCanceled { onResult(PurchaseResult.Cancelled) }
            purchaseFailed { throwable ->
                onResult(PurchaseResult.Error(throwable.message ?: "Bazaar purchase failed"))
            }
            failedToBeginFlow { throwable ->
                onResult(PurchaseResult.Error(throwable.message ?: "Failed to start Bazaar flow"))
            }
        }
    }

    override fun disconnect() {
        connection?.disconnect()
        connection = null
    }
}
