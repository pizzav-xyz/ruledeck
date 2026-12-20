package com.sysadmindoc.ruledeck.i18n

import android.app.Activity
import android.app.Application
import android.app.LocaleManager
import android.content.ComponentCallbacks
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.os.LocaleList
import java.util.Locale

/** Apply English to application and activity resources without changing the phone's language. */
object AppLanguage {
    fun install(app: Application) {
        // Clear any Android 13+ override restored from a multilingual build.
        if (Build.VERSION.SDK_INT >= 33) {
            app.getSystemService(LocaleManager::class.java)?.let { manager ->
                if (!manager.applicationLocales.isEmpty) manager.applicationLocales = LocaleList.getEmptyLocaleList()
            }
        }
        applyTo(app)
        app.registerComponentCallbacks(object : ComponentCallbacks {
            override fun onConfigurationChanged(newConfig: Configuration) {
                applyTo(app)
            }
            @Deprecated("Deprecated in Java")
            override fun onLowMemory() = Unit
        })
        app.registerActivityLifecycleCallbacks(object : Application.ActivityLifecycleCallbacks {
            override fun onActivityPreCreated(activity: Activity, savedInstanceState: Bundle?) = applyTo(activity)
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = applyTo(activity)
            override fun onActivityDestroyed(activity: Activity) = Unit
            override fun onActivityStarted(activity: Activity) = Unit
            override fun onActivityResumed(activity: Activity) = Unit
            override fun onActivityPaused(activity: Activity) = Unit
            override fun onActivityStopped(activity: Activity) = Unit
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
        })
    }

    @Suppress("DEPRECATION")
    private fun applyTo(context: Context) {
        val locale = Locale.US
        if (Locale.getDefault() != locale) Locale.setDefault(locale)
        val resources = context.resources
        if (resources.configuration.locales[0] == locale) return
        val config = Configuration(resources.configuration)
        config.setLocales(LocaleList(locale))
        resources.updateConfiguration(config, resources.displayMetrics)
    }
}
