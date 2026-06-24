package com.pragma.agent.worker

import android.content.Context
import androidx.work.WorkManager

object AgentWorkManager {

    private var initialized = false

    fun initialize(context: Context) {
        if (!initialized) {
            WorkManager.getInstance(context)
            initialized = true
        }
    }
}
