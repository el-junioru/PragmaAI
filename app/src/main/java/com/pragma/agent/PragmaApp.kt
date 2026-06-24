package com.pragma.agent

import android.app.Application
import androidx.work.Configuration
import com.pragma.agent.notification.NotificationHelper
import com.pragma.agent.worker.AgentWorkManager

class PragmaApp : Application(), Configuration.Provider {

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannel(this)
        AgentWorkManager.initialize(this)
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setMinimumLoggingLevel(android.util.Log.INFO)
            .build()
}
