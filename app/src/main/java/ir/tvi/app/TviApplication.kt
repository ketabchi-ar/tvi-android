package ir.tvi.app

import android.app.Application
import ir.tvi.app.analytics.AnalyticsTracker
import ir.tvi.app.store.StoreServicesImpl

class TviApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AnalyticsTracker.init(this)
        StoreServicesImpl.ads.initialize(this)
    }
}
