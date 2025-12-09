package org.group1.transport

import android.app.Application
import org.group1.transport.db.dbModule
import org.group1.transport.notification.NotificationHelper
import org.group1.transport.ui.uiModule
import org.group1.transport.ui.screen.analytics.functions.analyticsModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class App: Application() {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@App)
            modules(dbModule, uiModule, analyticsModule)
        }

        // Initialize notification channel
        NotificationHelper.createNotificationChannel(this)
    }
}
