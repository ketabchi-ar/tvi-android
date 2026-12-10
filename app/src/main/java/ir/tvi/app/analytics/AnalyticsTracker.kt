package ir.tvi.app.analytics

import android.content.Context
import android.os.Bundle
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics
import com.microsoft.clarity.Clarity
import com.microsoft.clarity.ClarityConfig
import ir.tvi.app.BuildConfig

/**
 * Unified analytics facade for Firebase Analytics (GA4) and Microsoft Clarity.
 * Gracefully no-ops when a provider's config/keys are not yet supplied.
 */
object AnalyticsTracker {

    private var firebaseAnalytics: FirebaseAnalytics? = null
    private var clarityEnabled: Boolean = false

    fun init(context: Context) {
        initFirebase(context)
        initClarity(context)
    }

    private fun initFirebase(context: Context) {
        runCatching {
            if (FirebaseApp.getApps(context).isNotEmpty()) {
                firebaseAnalytics = FirebaseAnalytics.getInstance(context).apply {
                    setUserProperty("store_flavor", BuildConfig.STORE_NAME)
                }
            }
        }
    }

    private fun initClarity(context: Context) {
        val projectId = BuildConfig.CLARITY_PROJECT_ID.trim()
        if (projectId.isEmpty()) return
        runCatching {
            val config = ClarityConfig(projectId = projectId)
            Clarity.initialize(context, config)
            Clarity.setCustomTag("store_flavor", BuildConfig.STORE_NAME)
            clarityEnabled = true
        }
    }

    fun logScreen(screenName: String) {
        firebaseAnalytics?.let { fa ->
            val bundle = Bundle().apply {
                putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
                putString("store_flavor", BuildConfig.STORE_NAME)
            }
            fa.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, bundle)
        }
        if (clarityEnabled) {
            runCatching { Clarity.setCurrentScreenName(screenName) }
        }
    }

    fun logEvent(name: String, params: Map<String, String> = emptyMap()) {
        firebaseAnalytics?.let { fa ->
            val bundle = Bundle().apply {
                putString("store_flavor", BuildConfig.STORE_NAME)
                params.forEach { (k, v) -> putString(k, v) }
            }
            fa.logEvent(name, bundle)
        }
        if (clarityEnabled) {
            runCatching { Clarity.sendCustomEvent(name) }
        }
    }
}
