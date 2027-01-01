package com.example.core.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AccentPreset
import com.example.ui.theme.AppearanceMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.cubeXDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "cubex_settings",
)

data class CubeXSettings(
    val selectedModelId: String = "cubex-nano-0.5b-gguf",
    val previewSimulatorEnabled: Boolean = false,
    val systemPrompt: String = "You are CubeX AI by CubeX Labs Inc. Respond with clarity, precision, and structured reasoning.",
    val temperature: Float = 0.7f,
    val maxTokens: Int = 1024,
    val contextWindow: Int = 4096,
    val streamingSpeed: Float = 1.0f,
    val saveHistoryLocally: Boolean = true,
    val hapticFeedbackEnabled: Boolean = true,
    val appearanceMode: AppearanceMode = AppearanceMode.VOID_BLACK,
    val accentPreset: AccentPreset = AccentPreset.ELECTRIC_BLUE,
    val glassIntensity: Float = 0.85f,
    val cubeSpeedMultiplier: Float = 1.0f,
    val ambientGlowEnabled: Boolean = true,
    val reduceMotion: Boolean = false,
    val customProviderEndpoint: String = "",
    val customProviderModelName: String = "",
)

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val SELECTED_MODEL = stringPreferencesKey("selected_model_id")
        val PREVIEW_SIMULATOR = booleanPreferencesKey("preview_simulator_enabled")
        val SYSTEM_PROMPT = stringPreferencesKey("system_prompt")
        val TEMPERATURE = floatPreferencesKey("temperature")
        val MAX_TOKENS = intPreferencesKey("max_tokens")
        val CONTEXT_WINDOW = intPreferencesKey("context_window")
        val STREAMING_SPEED = floatPreferencesKey("streaming_speed")
        val SAVE_HISTORY = booleanPreferencesKey("save_history_locally")
        val HAPTICS = booleanPreferencesKey("haptic_feedback_enabled")
        val APPEARANCE_MODE = stringPreferencesKey("appearance_mode")
        val ACCENT_PRESET = stringPreferencesKey("accent_preset")
        val GLASS_INTENSITY = floatPreferencesKey("glass_intensity")
        val CUBE_SPEED = floatPreferencesKey("cube_speed_multiplier")
        val AMBIENT_GLOW = booleanPreferencesKey("ambient_glow_enabled")
        val REDUCE_MOTION = booleanPreferencesKey("reduce_motion")
        val CUSTOM_ENDPOINT = stringPreferencesKey("custom_provider_endpoint")
        val CUSTOM_MODEL = stringPreferencesKey("custom_provider_model_name")
    }

    val settingsFlow: Flow<CubeXSettings> = context.cubeXDataStore.data.map { prefs ->
        val mode = prefs[Keys.APPEARANCE_MODE]?.let { name ->
            AppearanceMode.entries.firstOrNull { it.name == name }
        } ?: AppearanceMode.VOID_BLACK
        val accent = prefs[Keys.ACCENT_PRESET]?.let { name ->
            AccentPreset.entries.firstOrNull { it.name == name }
        } ?: AccentPreset.ELECTRIC_BLUE

        CubeXSettings(
            selectedModelId = prefs[Keys.SELECTED_MODEL] ?: "cubex-nano-0.5b-gguf",
            previewSimulatorEnabled = prefs[Keys.PREVIEW_SIMULATOR] ?: false,
            systemPrompt = prefs[Keys.SYSTEM_PROMPT]
                ?: CubeXSettings().systemPrompt,
            temperature = prefs[Keys.TEMPERATURE] ?: 0.7f,
            maxTokens = prefs[Keys.MAX_TOKENS] ?: 1024,
            contextWindow = prefs[Keys.CONTEXT_WINDOW] ?: 4096,
            streamingSpeed = prefs[Keys.STREAMING_SPEED] ?: 1.0f,
            saveHistoryLocally = prefs[Keys.SAVE_HISTORY] ?: true,
            hapticFeedbackEnabled = prefs[Keys.HAPTICS] ?: true,
            appearanceMode = mode,
            accentPreset = accent,
            glassIntensity = prefs[Keys.GLASS_INTENSITY] ?: 0.85f,
            cubeSpeedMultiplier = prefs[Keys.CUBE_SPEED] ?: 1.0f,
            ambientGlowEnabled = prefs[Keys.AMBIENT_GLOW] ?: true,
            reduceMotion = prefs[Keys.REDUCE_MOTION] ?: false,
            customProviderEndpoint = prefs[Keys.CUSTOM_ENDPOINT] ?: "",
            customProviderModelName = prefs[Keys.CUSTOM_MODEL] ?: "",
        )
    }

    suspend fun update(transform: (CubeXSettings) -> CubeXSettings) {
        context.cubeXDataStore.edit { prefs ->
            val current = CubeXSettings(
                selectedModelId = prefs[Keys.SELECTED_MODEL] ?: "cubex-nano-0.5b-gguf",
                previewSimulatorEnabled = prefs[Keys.PREVIEW_SIMULATOR] ?: false,
                systemPrompt = prefs[Keys.SYSTEM_PROMPT] ?: CubeXSettings().systemPrompt,
                temperature = prefs[Keys.TEMPERATURE] ?: 0.7f,
                maxTokens = prefs[Keys.MAX_TOKENS] ?: 1024,
                contextWindow = prefs[Keys.CONTEXT_WINDOW] ?: 4096,
                streamingSpeed = prefs[Keys.STREAMING_SPEED] ?: 1.0f,
                saveHistoryLocally = prefs[Keys.SAVE_HISTORY] ?: true,
                hapticFeedbackEnabled = prefs[Keys.HAPTICS] ?: true,
                appearanceMode = prefs[Keys.APPEARANCE_MODE]?.let { n ->
                    AppearanceMode.entries.firstOrNull { it.name == n }
                } ?: AppearanceMode.VOID_BLACK,
                accentPreset = prefs[Keys.ACCENT_PRESET]?.let { n ->
                    AccentPreset.entries.firstOrNull { it.name == n }
                } ?: AccentPreset.ELECTRIC_BLUE,
                glassIntensity = prefs[Keys.GLASS_INTENSITY] ?: 0.85f,
                cubeSpeedMultiplier = prefs[Keys.CUBE_SPEED] ?: 1.0f,
                ambientGlowEnabled = prefs[Keys.AMBIENT_GLOW] ?: true,
                reduceMotion = prefs[Keys.REDUCE_MOTION] ?: false,
                customProviderEndpoint = prefs[Keys.CUSTOM_ENDPOINT] ?: "",
                customProviderModelName = prefs[Keys.CUSTOM_MODEL] ?: "",
            )
            val next = transform(current)
            prefs[Keys.SELECTED_MODEL] = next.selectedModelId
            prefs[Keys.PREVIEW_SIMULATOR] = next.previewSimulatorEnabled
            prefs[Keys.SYSTEM_PROMPT] = next.systemPrompt
            prefs[Keys.TEMPERATURE] = next.temperature
            prefs[Keys.MAX_TOKENS] = next.maxTokens
            prefs[Keys.CONTEXT_WINDOW] = next.contextWindow
            prefs[Keys.STREAMING_SPEED] = next.streamingSpeed
            prefs[Keys.SAVE_HISTORY] = next.saveHistoryLocally
            prefs[Keys.HAPTICS] = next.hapticFeedbackEnabled
            prefs[Keys.APPEARANCE_MODE] = next.appearanceMode.name
            prefs[Keys.ACCENT_PRESET] = next.accentPreset.name
            prefs[Keys.GLASS_INTENSITY] = next.glassIntensity
            prefs[Keys.CUBE_SPEED] = next.cubeSpeedMultiplier
            prefs[Keys.AMBIENT_GLOW] = next.ambientGlowEnabled
            prefs[Keys.REDUCE_MOTION] = next.reduceMotion
            prefs[Keys.CUSTOM_ENDPOINT] = next.customProviderEndpoint
            prefs[Keys.CUSTOM_MODEL] = next.customProviderModelName
        }
    }

    suspend fun resetDefaults() {
        context.cubeXDataStore.edit { it.clear() }
    }
}
