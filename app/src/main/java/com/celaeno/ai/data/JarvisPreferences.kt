package com.celaeno.ai.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Manages user settings and stores the Gemini API key exclusively in EncryptedSharedPreferences.
 */
class JarvisPreferences(context: Context) {

    private val appContext = context.applicationContext

    private val securePrefs: SharedPreferences by lazy {
        val masterKey = MasterKey.Builder(appContext)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            appContext,
            SECURE_PREFS_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    private val prefs: SharedPreferences =
        appContext.getSharedPreferences(SETTINGS_PREFS_NAME, Context.MODE_PRIVATE)

    private val _maskedApiKeyFlow = MutableStateFlow(computeMaskedKey())
    val maskedApiKeyFlow: StateFlow<String> = _maskedApiKeyFlow.asStateFlow()

    private val _hasApiKeyFlow = MutableStateFlow(!getApiKey().isNullOrBlank())
    val hasApiKeyFlow: StateFlow<Boolean> = _hasApiKeyFlow.asStateFlow()

    private val _voiceFlow = MutableStateFlow(getVoice())
    val voiceFlow: StateFlow<String> = _voiceFlow.asStateFlow()

    private val _voicePitchFlow = MutableStateFlow(getVoicePitch())
    val voicePitchFlow: StateFlow<Float> = _voicePitchFlow.asStateFlow()

    private val _voiceSpeedFlow = MutableStateFlow(getVoiceSpeed())
    val voiceSpeedFlow: StateFlow<Float> = _voiceSpeedFlow.asStateFlow()

    private val _voicePersonaFlow = MutableStateFlow(getVoicePersona())
    val voicePersonaFlow: StateFlow<String> = _voicePersonaFlow.asStateFlow()

    private val _wakeWordEnabledFlow = MutableStateFlow(isWakeWordEnabled())
    val wakeWordEnabledFlow: StateFlow<Boolean> = _wakeWordEnabledFlow.asStateFlow()

    private val _isDarkThemeFlow = MutableStateFlow(isDarkTheme())
    val isDarkThemeFlow: StateFlow<Boolean> = _isDarkThemeFlow.asStateFlow()

    private val _userNameFlow = MutableStateFlow(getUserName())
    val userNameFlow: StateFlow<String> = _userNameFlow.asStateFlow()

    private val _languageFlow = MutableStateFlow(getLanguage())
    val languageFlow: StateFlow<String> = _languageFlow.asStateFlow()

    private val _aiModelFlow = MutableStateFlow(getAiModel())
    val aiModelFlow: StateFlow<String> = _aiModelFlow.asStateFlow()

    private val _customInstructionsFlow = MutableStateFlow(getCustomInstructions())
    val customInstructionsFlow: StateFlow<String> = _customInstructionsFlow.asStateFlow()

    private val _selectedBotFlow = MutableStateFlow(getSelectedBotId())
    val selectedBotFlow: StateFlow<String> = _selectedBotFlow.asStateFlow()

    private val _silenceTimeoutSecFlow = MutableStateFlow(getSilenceTimeoutSec())
    val silenceTimeoutSecFlow: StateFlow<Int> = _silenceTimeoutSecFlow.asStateFlow()

    private val _orbStyleFlow = MutableStateFlow(getOrbStyle())
    val orbStyleFlow: StateFlow<String> = _orbStyleFlow.asStateFlow()

    private val _orbSizeFlow = MutableStateFlow(getOrbSize())
    val orbSizeFlow: StateFlow<String> = _orbSizeFlow.asStateFlow()

    private val _orbPulseFlow = MutableStateFlow(isOrbPulseEnabled())
    val orbPulseFlow: StateFlow<Boolean> = _orbPulseFlow.asStateFlow()

    private val _orbSpeedFlow = MutableStateFlow(getOrbSpeed())
    val orbSpeedFlow: StateFlow<String> = _orbSpeedFlow.asStateFlow()

    private val _orbDensityFlow = MutableStateFlow(getOrbDensity())
    val orbDensityFlow: StateFlow<String> = _orbDensityFlow.asStateFlow()

    private val _screenShareIntervalSecFlow = MutableStateFlow(getScreenShareIntervalSec())
    val screenShareIntervalSecFlow: StateFlow<Int> = _screenShareIntervalSecFlow.asStateFlow()

    private val _sosNameFlow = MutableStateFlow(getSosName())
    val sosNameFlow: StateFlow<String> = _sosNameFlow.asStateFlow()

    private val _sosNumberFlow = MutableStateFlow(getSosNumber())
    val sosNumberFlow: StateFlow<String> = _sosNumberFlow.asStateFlow()

    fun getApiKey(): String? = securePrefs.getString(KEY_API_KEY, null)?.trim()?.ifBlank { null }

    fun setApiKey(rawKey: String) {
        val cleaned = rawKey.trim()
        if (cleaned.isEmpty()) {
            clearApiKey()
            return
        }
        securePrefs.edit().putString(KEY_API_KEY, cleaned).apply()
        refreshKeyFlows()
    }

    fun clearApiKey() {
        securePrefs.edit().remove(KEY_API_KEY).apply()
        refreshKeyFlows()
    }

    fun getVoice(): String {
        val saved = prefs.getString(KEY_VOICE, JarvisConstants.DEFAULT_VOICE)
        return if (saved != null && saved in JarvisConstants.ALL_VOICES) saved else JarvisConstants.DEFAULT_VOICE
    }

    fun setVoice(voiceName: String) {
        if (voiceName !in JarvisConstants.ALL_VOICES) return
        prefs.edit().putString(KEY_VOICE, voiceName).apply()
        _voiceFlow.value = voiceName
    }

    fun getVoicePitch(): Float = prefs.getFloat(KEY_VOICE_PITCH, 1.0f).coerceIn(0.7f, 1.3f)

    fun setVoicePitch(pitch: Float) {
        val clamped = pitch.coerceIn(0.7f, 1.3f)
        prefs.edit().putFloat(KEY_VOICE_PITCH, clamped).apply()
        _voicePitchFlow.value = clamped
    }

    fun getVoiceSpeed(): Float = prefs.getFloat(KEY_VOICE_SPEED, 1.0f).coerceIn(0.75f, 1.35f)

    fun setVoiceSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.75f, 1.35f)
        prefs.edit().putFloat(KEY_VOICE_SPEED, clamped).apply()
        _voiceSpeedFlow.value = clamped
    }

    fun getVoicePersona(): String {
        val saved = prefs.getString(KEY_VOICE_PERSONA, "warm") ?: "warm"
        return JarvisConstants.personaById(saved).id
    }

    fun setVoicePersona(personaId: String) {
        val safe = JarvisConstants.personaById(personaId).id
        prefs.edit().putString(KEY_VOICE_PERSONA, safe).apply()
        _voicePersonaFlow.value = safe
    }

    fun isWakeWordEnabled(): Boolean = prefs.getBoolean(KEY_WAKE_WORD, true)

    fun setWakeWordEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_WAKE_WORD, enabled).apply()
        _wakeWordEnabledFlow.value = enabled
    }

    fun isDarkTheme(): Boolean = prefs.getBoolean(KEY_DARK_THEME, false)

    fun setDarkTheme(isDark: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_THEME, isDark).apply()
        _isDarkThemeFlow.value = isDark
    }

    fun getUserName(): String = prefs.getString(KEY_USER_NAME, "")?.trim().orEmpty()

    fun setUserName(name: String) {
        val cleaned = name.trim()
        prefs.edit().putString(KEY_USER_NAME, cleaned).apply()
        _userNameFlow.value = cleaned
    }

    fun getLanguage(): String = prefs.getString(KEY_LANGUAGE, "auto")?.trim().orEmpty().ifBlank { "auto" }

    fun setLanguage(language: String) {
        val cleaned = language.trim().ifBlank { "auto" }
        prefs.edit().putString(KEY_LANGUAGE, cleaned).apply()
        _languageFlow.value = cleaned
    }

    fun getAiModel(): String =
        prefs.getString(KEY_AI_MODEL, JarvisConstants.GEMINI_MODEL)?.trim().orEmpty()
            .ifBlank { JarvisConstants.GEMINI_MODEL }

    fun setAiModel(modelId: String) {
        val cleaned = modelId.trim().ifBlank { JarvisConstants.GEMINI_MODEL }
        prefs.edit().putString(KEY_AI_MODEL, cleaned).apply()
        _aiModelFlow.value = cleaned
    }

    fun getCustomInstructions(): String =
        prefs.getString(KEY_CUSTOM_INSTRUCTIONS, "")?.trim().orEmpty()

    fun setCustomInstructions(text: String) {
        val cleaned = text.trim()
        prefs.edit().putString(KEY_CUSTOM_INSTRUCTIONS, cleaned).apply()
        _customInstructionsFlow.value = cleaned
    }

    fun getSelectedBotId(): String {
        val saved = prefs.getString(KEY_SELECTED_BOT, "celaeno") ?: "celaeno"
        return JarvisConstants.botById(saved).id
    }

    fun setSelectedBotId(botId: String) {
        val safe = JarvisConstants.botById(botId).id
        prefs.edit().putString(KEY_SELECTED_BOT, safe).apply()
        _selectedBotFlow.value = safe
    }

    fun getSilenceTimeoutSec(): Int =
        prefs.getInt(KEY_SILENCE_TIMEOUT_SEC, 15).coerceIn(10, 120)

    fun setSilenceTimeoutSec(seconds: Int) {
        val safe = seconds.coerceIn(10, 120)
        prefs.edit().putInt(KEY_SILENCE_TIMEOUT_SEC, safe).apply()
        _silenceTimeoutSecFlow.value = safe
    }

    fun getOrbStyle(): String {
        val saved = prefs.getString(KEY_ORB_STYLE, "spectrum") ?: "spectrum"
        return if (saved in JarvisConstants.ORB_STYLES) saved else "spectrum"
    }

    fun setOrbStyle(style: String) {
        if (style !in JarvisConstants.ORB_STYLES) return
        prefs.edit().putString(KEY_ORB_STYLE, style).apply()
        _orbStyleFlow.value = style
    }

    fun getOrbSize(): String {
        val saved = prefs.getString(KEY_ORB_SIZE, "medium") ?: "medium"
        return if (saved in JarvisConstants.ORB_SIZES) saved else "medium"
    }

    fun setOrbSize(size: String) {
        if (size !in JarvisConstants.ORB_SIZES) return
        prefs.edit().putString(KEY_ORB_SIZE, size).apply()
        _orbSizeFlow.value = size
    }

    fun isOrbPulseEnabled(): Boolean = prefs.getBoolean(KEY_ORB_PULSE, true)

    fun setOrbPulseEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ORB_PULSE, enabled).apply()
        _orbPulseFlow.value = enabled
    }

    fun getOrbSpeed(): String {
        val saved = prefs.getString(KEY_ORB_SPEED, "normal") ?: "normal"
        return if (saved in JarvisConstants.ORB_SPEEDS) saved else "normal"
    }

    fun setOrbSpeed(speed: String) {
        if (speed !in JarvisConstants.ORB_SPEEDS) return
        prefs.edit().putString(KEY_ORB_SPEED, speed).apply()
        _orbSpeedFlow.value = speed
    }

    fun getOrbDensity(): String {
        val saved = prefs.getString(KEY_ORB_DENSITY, "balanced") ?: "balanced"
        return if (saved in JarvisConstants.ORB_DENSITIES) saved else "balanced"
    }

    fun setOrbDensity(density: String) {
        if (density !in JarvisConstants.ORB_DENSITIES) return
        prefs.edit().putString(KEY_ORB_DENSITY, density).apply()
        _orbDensityFlow.value = density
    }

    fun getScreenShareIntervalSec(): Int =
        prefs.getInt(KEY_SCREEN_SHARE_INTERVAL_SEC, 2).coerceIn(1, 10)

    fun setScreenShareIntervalSec(seconds: Int) {
        val safe = seconds.coerceIn(1, 10)
        prefs.edit().putInt(KEY_SCREEN_SHARE_INTERVAL_SEC, safe).apply()
        _screenShareIntervalSecFlow.value = safe
    }

    fun getSosName(): String = prefs.getString(KEY_SOS_NAME, "")?.trim().orEmpty()

    fun getSosNumber(): String = prefs.getString(KEY_SOS_NUMBER, "")?.trim().orEmpty()

    fun setSosContact(name: String, number: String) {
        val cn = name.trim()
        val num = number.trim()
        prefs.edit().putString(KEY_SOS_NAME, cn).putString(KEY_SOS_NUMBER, num).apply()
        _sosNameFlow.value = cn
        _sosNumberFlow.value = num
    }

    fun hasShownBatteryPrompt(): Boolean = prefs.getBoolean(KEY_BATTERY_PROMPT_SHOWN, false)

    fun markBatteryPromptShown() {
        prefs.edit().putBoolean(KEY_BATTERY_PROMPT_SHOWN, true).apply()
    }

    private fun refreshKeyFlows() {
        _maskedApiKeyFlow.value = computeMaskedKey()
        _hasApiKeyFlow.value = !getApiKey().isNullOrBlank()
    }

    private fun computeMaskedKey(): String {
        val key = getApiKey() ?: return "not set"
        return if (key.length <= 4) "........" else "........" + key.takeLast(4)
    }

    companion object {
        private const val SECURE_PREFS_NAME = "celaeno_secure_prefs"
        private const val SETTINGS_PREFS_NAME = "celaeno_settings"
        private const val KEY_API_KEY = "gemini_api_key"
        private const val KEY_VOICE = "selected_voice"
        private const val KEY_VOICE_PITCH = "voice_pitch"
        private const val KEY_VOICE_SPEED = "voice_speed"
        private const val KEY_VOICE_PERSONA = "voice_persona"
        private const val KEY_WAKE_WORD = "wake_word_enabled"
        private const val KEY_DARK_THEME = "dark_theme"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_LANGUAGE = "language"
        private const val KEY_AI_MODEL = "ai_model"
        private const val KEY_CUSTOM_INSTRUCTIONS = "custom_instructions"
        private const val KEY_SELECTED_BOT = "selected_bot"
        private const val KEY_SILENCE_TIMEOUT_SEC = "silence_timeout_sec"
        private const val KEY_ORB_STYLE = "orb_style"
        private const val KEY_ORB_SIZE = "orb_size"
        private const val KEY_ORB_PULSE = "orb_pulse"
        private const val KEY_ORB_SPEED = "orb_speed"
        private const val KEY_ORB_DENSITY = "orb_density"
        private const val KEY_SCREEN_SHARE_INTERVAL_SEC = "screen_share_interval_sec"
        private const val KEY_SOS_NAME = "sos_name"
        private const val KEY_SOS_NUMBER = "sos_number"
        private const val KEY_BATTERY_PROMPT_SHOWN = "battery_prompt_shown"
    }
}
