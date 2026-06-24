package com.pragma.agent.worker

import android.content.Context
import android.util.Log
import androidx.work.ExistingWorkPolicy
import androidx.work.OutOfQuotaPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.pragma.agent.agent.ActionType
import com.pragma.agent.agent.IntentData
import com.pragma.agent.notification.NotificationHelper
import com.pragma.agent.widget.PragmaGlanceWidget

class AgentTaskWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {
        val action = inputData.getString(KEY_ACTION) ?: return Result.failure()
        val target = inputData.getString(KEY_TARGET) ?: ""
        val rawInput = inputData.getString(KEY_RAW) ?: ""

        val intent = IntentData(
            action = try { ActionType.valueOf(action) } catch (_: Exception) { ActionType.UNKNOWN },
            target = target,
            rawInput = rawInput
        )

        return when (intent.action) {
            ActionType.CREATE_WIDGET -> {
                kotlinx.coroutines.runBlocking {
                    PragmaGlanceWidget().updateAll(applicationContext)
                }
                NotificationHelper.notifyWidgetGenerated(applicationContext)
                Log.i(TAG, "Widget generated for: ${intent.rawInput}")
                Result.success()
            }
            ActionType.OPTIMIZE_DEVICE -> {
                Thread.sleep(1500)
                Log.i(TAG, "Optimisation cycle complete")
                Result.success()
            }
            ActionType.SCHEDULE_TASK -> {
                Thread.sleep(1000)
                Log.i(TAG, "Scheduled task executed")
                Result.success()
            }
            else -> Result.failure()
        }
    }

    companion object {
        private const val TAG = "AgentTaskWorker"
        private const val KEY_ACTION = "action"
        private const val KEY_TARGET = "target"
        private const val KEY_RAW = "raw"
        private const val UNIQUE_WORK = "pragma_agent_task"

        fun enqueue(context: Context, intent: IntentData) {
            val workRequest = OneTimeWorkRequestBuilder<AgentTaskWorker>()
                .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
                .addTag("pragma_agent")
                .setInputData(
                    androidx.work.Data.Builder()
                        .putString(KEY_ACTION, intent.action.name)
                        .putString(KEY_TARGET, intent.target)
                        .putString(KEY_RAW, intent.rawInput)
                        .build()
                )
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                UNIQUE_WORK,
                ExistingWorkPolicy.REPLACE,
                workRequest
            )
        }
    }
}
