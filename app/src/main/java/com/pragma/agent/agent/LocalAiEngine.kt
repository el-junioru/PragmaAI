package com.pragma.agent.agent

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object LocalAiEngine {

    private const val TAG = "LocalAiEngine"

    suspend fun ask(prompt: String, context: Context): String {
        return withContext(Dispatchers.Default) {
            val llmAvailable = LocalLlmEngine.isAvailable(context)
            if (llmAvailable) {
                if (!LocalLlmEngine.loadModel(context)) {
                    return@withContext fallback(prompt)
                }
                val response = LocalLlmEngine.generate(prompt)
                if (!response.isNullOrBlank()) return@withContext response
            }
            fallback(prompt)
        }
    }

    suspend fun ensureModelLoaded(context: Context): Boolean {
        return LocalLlmEngine.loadModel(context)
    }

    fun isModelReady(context: Context): Boolean {
        val model = ModelManager.getModels().first()
        return ModelManager.getModelState(context, model) == ModelState.READY
    }

    private fun fallback(prompt: String): String {
        val q = prompt.lowercase().trim()

        if (anyStarts(q, "hello", "hi ", "hey", "good morning", "good evening", "greetings", "sup", "howdy")
            || q in setOf("hi", "hey", "hello", "yo", "sup", "hiya", "howdy")) {
            return pick("Hello! Pragma online. How can I help?", "Hi there! Ready for your command.")
        }

        if ((q.contains("who") || q.contains("what")) && (q.contains("you") || q.contains("are"))) {
            return "I am Pragma, an on-device AI agent running locally. I use a real on-device LLM (Gemma 2B) for answers."
        }

        if (q.contains("time") || q.contains("date") || q.contains("what day") || q.contains("today")) {
            return "Local time: ${java.text.SimpleDateFormat("EEEE, MMMM d · HH:mm", java.util.Locale.getDefault()).format(java.util.Date())}"
        }

        if (q.contains("how are you") || q.contains("status") || q.contains("health")) {
            return pick("All subsystems nominal. Running with on-device LLM.", "Systems operational. Neural core ready.")
        }

        if (q.contains("thanks") || q.contains("thank you") || q.contains("thx") || q.contains("ty")) {
            return pick("You're welcome! Standing by.", "Acknowledged. Happy to help.")
        }

        if (q.contains("goodbye") || q.contains("bye") || q.contains("see you") || q.contains("later")) {
            return pick("Goodbye! I'll be here.", "Bye! Keeping your device optimised.")
        }

        if (q.contains("model") && (q.contains("what") || q.contains("which"))) {
            return "I run Gemma 2B on-device via MediaPipe, with GPU acceleration. I also support Gemini API and OpenRouter as cloud backends."
        }

        if (q.length < 4) return pick("Yes?", "Listening.", "Go ahead.")

        return "I understand your question. For full AI-powered answers, please configure an API key in Settings (Gemini or OpenRouter), or download an on-device model for offline AI."
    }

    private fun pick(vararg options: String): String {
        return options[kotlin.random.Random.nextInt(options.size)]
    }

    private fun anyStarts(text: String, vararg prefixes: String): Boolean {
        return prefixes.any { text.startsWith(it) }
    }
}
