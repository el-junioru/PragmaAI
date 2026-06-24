package com.pragma.agent.agent

import android.content.Context
import com.pragma.agent.storage.ConfigDataStore
import com.pragma.agent.worker.AgentTaskWorker
import kotlinx.coroutines.runBlocking
import kotlin.text.Regex

enum class AiBackend(val label: String) {
    LLAMA_ONDEVICE("Gemma 2B (on-device)"),
    GEMINI_API("Gemini API"),
    OPENROUTER("OpenRouter"),
    NONE("Not configured")
}

object AgentEngine {

    private val widgetPattern = Regex("""(?i)(make|create|build|generate|add)\s.*(clock|widget|layout|ui|face)""")
    private val optimizePattern = Regex("""(?i)(optimize?|clean|boost|speed|performance|tune|defrag|clear)""")
    private val schedulePattern = Regex("""(?i)(schedule|queue|defer|remind|plan)\s.*(task|job|action|reminder)""")
    private val statusPattern = Regex("""(?i)(status|health|state|report|diagnostic|what.+(up|now)|how are you)""")

    private fun parse(raw: String): IntentData {
        val input = raw.trim()
        return when {
            widgetPattern.containsMatchIn(input) ->
                IntentData(ActionType.CREATE_WIDGET, "widget", rawInput = input)
            optimizePattern.containsMatchIn(input) ->
                IntentData(ActionType.OPTIMIZE_DEVICE, "device", rawInput = input)
            schedulePattern.containsMatchIn(input) ->
                IntentData(ActionType.SCHEDULE_TASK, "scheduled", rawInput = input)
            statusPattern.containsMatchIn(input) ->
                IntentData(ActionType.QUERY_STATUS, "system", rawInput = input)
            else -> {
                val first = input.split("\\s+".toRegex()).firstOrNull()?.lowercase() ?: ""
                IntentData(ActionType.UNKNOWN, first, rawInput = input)
            }
        }
    }

    fun process(input: String, context: Context? = null): String {
        val intent = parse(input)

        if (intent.action != ActionType.UNKNOWN && intent.action != ActionType.QUERY_STATUS) {
            context?.let { AgentTaskWorker.enqueue(it, intent) }
        }

        if (context != null) {
            val response = runBlocking {
                tryApi(context, intent.rawInput)
                    ?: tryLocalModel(intent.rawInput, context)
            } ?: ""
            if (response.isNotBlank()) return "> $response"
        }

        return "> ${ConversationProfile.buildAcknowledgement(intent)}"
    }

    fun getActiveBackend(context: Context?): AiBackend {
        if (context == null) return AiBackend.NONE
        return runBlocking {
            val provider = ConfigDataStore.getAiProvider(context)
            when (provider) {
                AiProvider.GEMINI -> {
                    val key = ConfigDataStore.getApiKey(context)
                    if (!key.isNullOrBlank()) AiBackend.GEMINI_API
                    else if (LocalLlmEngine.isAvailable(context)) AiBackend.LLAMA_ONDEVICE
                    else AiBackend.NONE
                }
                AiProvider.OPENROUTER -> {
                    val key = ConfigDataStore.getOpenRouterKey(context)
                    if (!key.isNullOrBlank()) AiBackend.OPENROUTER
                    else if (LocalLlmEngine.isAvailable(context)) AiBackend.LLAMA_ONDEVICE
                    else AiBackend.NONE
                }
                AiProvider.LOCAL -> {
                    if (LocalLlmEngine.isAvailable(context)) AiBackend.LLAMA_ONDEVICE
                    else AiBackend.NONE
                }
            }
        }
    }

    private suspend fun tryApi(context: Context, prompt: String): String? {
        val provider = ConfigDataStore.getAiProvider(context)
        val apiKey = when (provider) {
            AiProvider.GEMINI -> ConfigDataStore.getApiKey(context)
            AiProvider.OPENROUTER -> ConfigDataStore.getOpenRouterKey(context)
            AiProvider.LOCAL -> null
        }
        if (apiKey.isNullOrBlank()) return null
        return AiClient.ask(prompt, apiKey, provider)
    }

    private suspend fun tryLocalModel(prompt: String, context: Context): String? {
        if (!LocalLlmEngine.isAvailable(context)) return null
        if (!LocalLlmEngine.loadModel(context)) return null
        return LocalLlmEngine.generate(prompt)
    }
}
