package com.additionalany.app

import android.app.Application
import com.additionalany.app.data.local.PreferencesManager
import com.additionalany.app.notification.NotificationHelper
import com.additionalany.app.notification.WorkScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AdditionalAnyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannels(this)

        val prefs = PreferencesManager(this)
        CoroutineScope(Dispatchers.IO).launch {
            val hours = prefs.refreshIntervalHours.first()
            WorkScheduler.schedule(this@AdditionalAnyApp, hours)
        }
    }
}
