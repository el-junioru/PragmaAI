package com.pragma.agent.storage

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.pragma.agent.agent.AiProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.pragmaDataStore by preferencesDataStore(name = "pragma_agent_config")

object ConfigDataStore {

    private val KEY_GEMINI_API = stringPreferencesKey("gemini_api_key")
    private val KEY_OPENROUTER_API = stringPreferencesKey("openrouter_api_key")
    private val KEY_AI_PROVIDER = stringPreferencesKey("ai_provider")
    private val KEY_ROBOT_AUTO_ROTATE = stringPreferencesKey("robot_auto_rotate")
    private val KEY_STAR_DENSITY = stringPreferencesKey("star_density")

    suspend fun saveApiKey(context: Context, key: String) {
        context.pragmaDataStore.edit { it[KEY_GEMINI_API] = key }
    }

    suspend fun getApiKey(context: Context): String? {
        return context.pragmaDataStore.data.first()[KEY_GEMINI_API]
    }

    suspend fun saveOpenRouterKey(context: Context, key: String) {
        context.pragmaDataStore.edit { it[KEY_OPENROUTER_API] = key }
    }

    suspend fun getOpenRouterKey(context: Context): String? {
        return context.pragmaDataStore.data.first()[KEY_OPENROUTER_API]
    }

    suspend fun saveAiProvider(context: Context, provider: AiProvider) {
        context.pragmaDataStore.edit { it[KEY_AI_PROVIDER] = provider.name }
    }

    suspend fun getAiProvider(context: Context): AiProvider {
        val name = context.pragmaDataStore.data.first()[KEY_AI_PROVIDER] ?: return AiProvider.LOCAL
        return try { AiProvider.valueOf(name) } catch (_: Exception) { AiProvider.LOCAL }
    }

    fun aiProviderFlow(context: Context): Flow<AiProvider> {
        return context.pragmaDataStore.data.map { prefs ->
            val name = prefs[KEY_AI_PROVIDER] ?: return@map AiProvider.LOCAL
            try { AiProvider.valueOf(name) } catch (_: Exception) { AiProvider.LOCAL }
        }
    }

    suspend fun saveRobotAutoRotate(context: Context, enabled: Boolean) {
        context.pragmaDataStore.edit { it[KEY_ROBOT_AUTO_ROTATE] = enabled.toString() }
    }

    suspend fun getRobotAutoRotate(context: Context): Boolean {
        return context.pragmaDataStore.data.first()[KEY_ROBOT_AUTO_ROTATE]?.toBooleanStrictOrNull() ?: true
    }

    fun robotAutoRotateFlow(context: Context): Flow<Boolean> {
        return context.pragmaDataStore.data.map { it[KEY_ROBOT_AUTO_ROTATE]?.toBooleanStrictOrNull() ?: true }
    }

    suspend fun saveStarDensity(context: Context, density: Int) {
        context.pragmaDataStore.edit { it[KEY_STAR_DENSITY] = density.toString() }
    }

    suspend fun getStarDensity(context: Context): Int {
        return context.pragmaDataStore.data.first()[KEY_STAR_DENSITY]?.toIntOrNull() ?: 60
    }

    fun starDensityFlow(context: Context): Flow<Int> {
        return context.pragmaDataStore.data.map { it[KEY_STAR_DENSITY]?.toIntOrNull() ?: 60 }
    }
}
