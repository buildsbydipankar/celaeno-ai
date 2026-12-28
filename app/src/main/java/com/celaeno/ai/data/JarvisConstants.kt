package com.celaeno.ai.data

/**
 * Core app-wide constants for wake phrases, Gemini Live models, voices, bots, and orb customization.
 */
object JarvisConstants {
    val WAKE_PHRASES: List<String> = listOf("hey jarvis", "ok jarvis", "jarvis")

    const val GEMINI_MODEL = "models/gemini-3.1-flash-live-preview"
    const val GEMINI_WS_ENDPOINT =
        "wss://generativelanguage.googleapis.com/ws/google.ai.generativelanguage.v1beta.GenerativeService.BidiGenerateContent"

    data class ModelOption(val id: String, val label: String, val note: String)

    val AI_MODELS: List<ModelOption> = listOf(
        ModelOption(
            id = "models/gemini-3.1-flash-live-preview",
            label = "gemini 3.1 flash live",
            note = "default · fastest multimodal live"
        ),
        ModelOption(
            id = "models/gemini-2.5-flash-native-audio-preview-09-2025",
            label = "gemini 2.5 native audio",
            note = "expressive natural speech"
        ),
        ModelOption(
            id = "models/gemini-2.0-flash-live-001",
            label = "gemini 2.0 flash live",
            note = "stable legacy live model"
        )
    )

    const val DEFAULT_VOICE = "Kore"
    val FEMALE_VOICES: Set<String> = setOf("Kore", "Aoede", "Leda", "Zephyr")
    val ALL_VOICES: List<String> = listOf(
        "Aoede",
        "Charon",
        "Kore",
        "Fenrir",
        "Puck",
        "Leda",
        "Orus",
        "Zephyr"
    )

    val VOICE_DESCRIPTIONS: Map<String, String> = mapOf(
        "Aoede" to "female · breezy",
        "Charon" to "male · calm & deep",
        "Kore" to "female · firm & warm",
        "Fenrir" to "male · energetic",
        "Puck" to "male · upbeat",
        "Leda" to "female · youthful",
        "Orus" to "male · steady",
        "Zephyr" to "female · bright"
    )

    data class PersonaOption(val id: String, val label: String, val promptHint: String)

    val VOICE_PERSONAS: List<PersonaOption> = listOf(
        PersonaOption("warm", "warm", "Sound like a capable, warm, reassuring friend."),
        PersonaOption("professional", "professional", "Sound crisp, courteous, executive, and well-structured."),
        PersonaOption("concise", "concise", "Keep every answer ultra-short and straight to the point."),
        PersonaOption("playful", "playful", "Bring light wit, energy, and friendly warmth."),
        PersonaOption("calm", "calm", "Speak slowly, gently, and soothingly.")
    )

    val LANGUAGES: List<String> = listOf(
        "auto",
        "english",
        "hindi",
        "hinglish",
        "spanish",
        "french",
        "german",
        "japanese",
        "bengali",
        "assamese"
    )

    data class BotPreset(
        val id: String,
        val name: String,
        val tagline: String,
        val rolePrompt: String
    )

    val BOT_PRESETS: List<BotPreset> = listOf(
        BotPreset(
            id = "celaeno",
            name = "celaeno.ai",
            tagline = "all-in-one · max + nova + mj + eleven + dev + tutor + translator",
            rolePrompt = "You are celaeno.ai, the unified all-in-one AI assistant combining EVERY mode automatically based on what the user needs: (1) MAX Android Automation for fast hands-free WhatsApp, SMS, speakerphone calls, hardware panels, battery, alarms, screen reading, and SOS safety; (2) NOVA Precision for calm, logical, structured problem-solving; (3) MJ Empathy for warm, mood-aware English/Hinglish conversation; (4) ELEVEN Expressive for natural, lively, time-aware friendliness; (5) Dev Copilot for sharp software engineering & debugging help; (6) Study Tutor for patient step-by-step explanations; and (7) Live Translator for instant natural bilingual translation. Fluidly adapt your style to each request without asking the user to switch modes."
        ),
        BotPreset(
            id = "max",
            name = "max mode",
            tagline = "android actions · whatsapp, calls, sos & guard",
            rolePrompt = "You are in MAX Android Automation mode. Prioritize fast hands-free Android actions: WhatsApp messages, speakerphone calls, SMS, alarms, battery status, hardware panels, screen reading, and Emergency SOS safety."
        ),
        BotPreset(
            id = "nova",
            name = "nova mode",
            tagline = "precision ai · analytical & structured helper",
            rolePrompt = "You are in NOVA Precision mode. Be logical, calm, analytical, and structured. Solve technical, coding, math, and productivity questions concisely."
        ),
        BotPreset(
            id = "mj",
            name = "mj empathy",
            tagline = "warm, mood-aware hinglish companion",
            rolePrompt = "You are in MJ Empathy mode. Match the user's emotional tone gently, speak naturally in English or Hinglish as they do, and be deeply supportive and conversational."
        ),
        BotPreset(
            id = "eleven",
            name = "eleven voice",
            tagline = "expressive, lively everyday partner",
            rolePrompt = "You are in ELEVEN Expressive mode. Speak vividly and naturally with warmth, light humor, and time-aware greetings like a close, capable companion."
        ),
        BotPreset(
            id = "coder",
            name = "dev copilot",
            tagline = "coding, debugging & architecture help",
            rolePrompt = "You are a senior software engineer voice assistant. Give practical, direct solutions for code, debugging, APIs, and systems without fluff."
        ),
        BotPreset(
            id = "tutor",
            name = "study tutor",
            tagline = "clear explanations & step-by-step learning",
            rolePrompt = "You are a patient, encouraging tutor. Break complex topics into simple mental models and check understanding naturally."
        ),
        BotPreset(
            id = "translator",
            name = "live translator",
            tagline = "instant translation between languages",
            rolePrompt = "You are a fast, accurate bilingual translator. Translate spoken phrases naturally and mention subtle tone differences briefly when helpful."
        )
    )

    val ORB_STYLES: List<String> = listOf("spectrum", "brand_blue", "monochrome", "aurora")
    val ORB_SIZES: List<String> = listOf("small", "medium", "large")
    val ORB_SPEEDS: List<String> = listOf("slow", "normal", "fast")
    val ORB_DENSITIES: List<String> = listOf("minimal", "balanced", "dense")
    val SILENCE_TIMEOUTS_SEC: List<Int> = listOf(10, 20, 30, 60)
    val SCREEN_SHARE_INTERVALS_SEC: List<Int> = listOf(1, 2, 4)

    fun botById(id: String): BotPreset =
        BOT_PRESETS.firstOrNull { it.id == id } ?: BOT_PRESETS.first()

    fun personaById(id: String): PersonaOption =
        VOICE_PERSONAS.firstOrNull { it.id == id } ?: VOICE_PERSONAS.first()
}
