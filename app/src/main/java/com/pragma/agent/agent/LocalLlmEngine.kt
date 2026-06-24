package com.pragma.agent.agent

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object LocalLlmEngine {

    private const val TAG = "LocalLlmEngine"
    private const val MAX_TOKENS = 512
    private const val TEMPERATURE = 0.7f
    private const val TOP_K = 40
    private const val TOP_P = 0.95f

    private var generator: Any? = null

    private val systemContext = """
You are Pragma, a helpful on-device AI assistant running locally on Android.
Answer any question knowledgeably and concisely in 2-4 sentences.
No markdown, no emoji, no greetings.
""".trimIndent()

    suspend fun isAvailable(context: Context): Boolean {
        val model = ModelManager.getModels().first()
        return ModelManager.getModelState(context, model) == ModelState.READY
    }

    suspend fun loadModel(context: Context): Boolean = withContext(Dispatchers.IO) {
        if (generator != null) return@withContext true
        try {
            val model = ModelManager.getModels().first()
            val modelFile = ModelManager.getModelFile(context, model)
            if (!modelFile.exists()) return@withContext false

            val options = Class.forName("com.google.mediapipe.tasks.genai.llm.TextGeneratorOptions")
                .getMethod("builder")
                .invoke(null)
            options::class.java.getMethod("setModelPath", String::class.java)
                .invoke(options, modelFile.absolutePath)
            options::class.java.getMethod("setMaxTokens", Int::class.java)
                .invoke(options, MAX_TOKENS)
            options::class.java.getMethod("setTemperature", Float::class.java)
                .invoke(options, TEMPERATURE)
            options::class.java.getMethod("setTopK", Int::class.java)
                .invoke(options, TOP_K)
            options::class.java.getMethod("setTopP", Float::class.java)
                .invoke(options, TOP_P)

            val built = options::class.java.getMethod("build").invoke(options)
            val genClass = Class.forName("com.google.mediapipe.tasks.genai.llm.TextGenerator")
            generator = genClass.getMethod("createFromOptions", Context::class.java, built::class.java)
                .invoke(null, context, built)

            Log.i(TAG, "MediaPipe LLM model loaded successfully")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load MediaPipe model", e)
            false
        }
    }

    suspend fun generate(prompt: String): String? = withContext(Dispatchers.IO) {
        try {
            val gen = generator ?: return@withContext null
            val fullPrompt = "$systemContext\n\nUser: $prompt\n\nPragma:"

            val genClass = gen::class.java
            val response = if (genClass.methods.any { it.name == "generate" && it.parameterCount == 1 }) {
                genClass.getMethod("generate", String::class.java).invoke(gen, fullPrompt)?.toString()
            } else {
                val session = genClass.getMethod("createSession").invoke(gen)
                session::class.java.getMethod("generate", String::class.java).invoke(session, fullPrompt)?.toString()
            }

            response?.trim()?.take(2000)
        } catch (e: Exception) {
            Log.e(TAG, "MediaPipe inference failed", e)
            null
        }
    }

    fun unload() {
        generator = null
    }
}
