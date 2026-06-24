package com.pragma.agent.agent

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

enum class AiProvider(val displayName: String) {
    GEMINI("Gemini 2.0 Flash (free)"),
    OPENROUTER("OpenRouter (DeepSeek/GPT/Claude)"),
    LOCAL("Local on-device LLM (Gemma 2B)")
}

object AiClient {

    private const val GEMINI_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent"
    private const val OPENROUTER_URL = "https://openrouter.ai/api/v1/chat/completions"
    private const val OPENROUTER_MODEL = "deepseek/deepseek-chat-v3-0324:free"

    private val systemPrompt = """
You are Pragma, an on-device system agent running locally on Android.
You answer any question knowledgeably and concisely — no topic is off-limits.
Respond in 2-4 sentences. No markdown, no emoji, no greetings.
""".trimIndent()

    suspend fun ask(prompt: String, apiKey: String, provider: AiProvider): String? {
        return withContext(Dispatchers.IO) {
            when (provider) {
                AiProvider.GEMINI -> askGemini(prompt, apiKey)
                AiProvider.OPENROUTER -> askOpenRouter(prompt, apiKey)
                AiProvider.LOCAL -> null
            }
        }
    }

    private suspend fun askGemini(prompt: String, apiKey: String): String? {
        if (apiKey.isBlank()) return null
        return try {
            val url = URL("$GEMINI_URL?key=$apiKey")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.doOutput = true
            conn.connectTimeout = 15000
            conn.readTimeout = 20000

            val body = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "user")
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply { put("text", "$systemPrompt\n\n$prompt") })
                        })
                    })
                })
                put("generationConfig", JSONObject().apply {
                    put("maxOutputTokens", 500)
                    put("temperature", 0.7)
                })
            }

            OutputStreamWriter(conn.outputStream).use { it.write(body.toString()) }
            if (conn.responseCode != 200) return null

            val response = conn.inputStream.bufferedReader().readText()
            JSONObject(response)
                .getJSONArray("candidates")
                .getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text")
                .trim()
        } catch (_: Exception) { null }
    }

    private suspend fun askOpenRouter(prompt: String, apiKey: String): String? {
        if (apiKey.isBlank()) return null
        return try {
            val url = URL(OPENROUTER_URL)
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.setRequestProperty("Authorization", "Bearer $apiKey")
            conn.setRequestProperty("HTTP-Referer", "https://pragma.app")
            conn.setRequestProperty("X-Title", "Pragma")
            conn.doOutput = true
            conn.connectTimeout = 15000
            conn.readTimeout = 20000

            val body = JSONObject().apply {
                put("model", OPENROUTER_MODEL)
                put("messages", JSONArray().apply {
                    put(JSONObject().apply { put("role", "system"); put("content", systemPrompt) })
                    put(JSONObject().apply { put("role", "user"); put("content", prompt) })
                })
                put("max_tokens", 500)
                put("temperature", 0.7)
            }

            OutputStreamWriter(conn.outputStream).use { it.write(body.toString()) }
            if (conn.responseCode != 200) return null

            val response = conn.inputStream.bufferedReader().readText()
            JSONObject(response)
                .getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content")
                .trim()
        } catch (_: Exception) { null }
    }
}
