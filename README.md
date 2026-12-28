<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/banner-dark.png">
  <source media="(prefers-color-scheme: light)" srcset="docs/banner-light.png">
  <img alt="celaeno.ai" src="docs/banner-light.png" width="380">
</picture>

### Your open-source, voice-first Android AI assistant & automation companion

Powered by **Google Gemini Live API**, offline **Vosk** wake-word detection, **Jetpack Compose**, and Android Accessibility automation — with **zero cloud storage**, **no ads**, and your own **encrypted API key**.

<p>
  <a href="https://github.com/buildsbydipankar/celaeno-ai/releases/latest">
    <img src="https://img.shields.io/badge/Download_APK-v1.0.0-2078C4?style=for-the-badge&logo=android&logoColor=white" alt="Download APK">
  </a>
  <a href="https://github.com/buildsbydipankar/celaeno-ai/stargazers">
    <img src="https://img.shields.io/github/stars/buildsbydipankar/celaeno-ai?style=for-the-badge&color=4BA3E3" alt="GitHub Stars">
  </a>
  <a href="LICENSE">
    <img src="https://img.shields.io/badge/License-MIT-10B981?style=for-the-badge" alt="MIT License">
  </a>
</p>

<p>
  <img src="https://img.shields.io/badge/Android-8.0%2B_(API_26--34)-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android 8.0+">
  <img src="https://img.shields.io/badge/Kotlin-2.0.20-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin 2.0.20">
  <img src="https://img.shields.io/badge/Jetpack_Compose-BOM_2024.10.00-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/Gemini_Live-WebSocket-4285F4?style=flat-square&logo=googlegemini&logoColor=white" alt="Gemini Live">
  <img src="https://img.shields.io/badge/Wake_Word-Vosk_Offline-069182?style=flat-square" alt="Vosk Offline">
  <img src="https://img.shields.io/badge/Package-com.celaeno.ai-2078C4?style=flat-square" alt="com.celaeno.ai">
</p>

</div>

---

## Preview

<p align="center">
  <img src="docs/showcase.png" alt="celaeno.ai UI Showcase — Dark & Light Home, Settings Hub, Voice Page, and About Page" width="100%">
</p>

<p align="center">
  <sub><i>Rendered UI design previews from the Jetpack Compose layouts, brand palette, and bundled logo assets.</i></sub>
</p>

<p align="center">
  <img src="docs/icon-round.png" alt="celaeno.ai Round Launcher Icon" width="96">&nbsp;&nbsp;&nbsp;
  <img src="docs/icon-adaptive.png" alt="celaeno.ai Adaptive Launcher Icon" width="96">
</p>

---

## Why celaeno.ai?

- **Bring Your Own Key (Encrypted Locally):** Your Google Gemini API key is stored strictly on-device inside Android `EncryptedSharedPreferences` (hardware-backed `AES256_GCM` / `AES256_SIV`). No middleman server, no subscriptions, no tracking.
- **Ultra-Low-Latency Live Voice:** Streams bi-directional PCM audio over WebSockets directly to **Gemini Live** (`16 kHz` in / `24 kHz` out) with natural barge-in interruption handling.
- **Offline Wake Word:** Bundled **Vosk** `model-en-us` runs completely offline in a microphone foreground service so no audio leaves your device until activated.
- **Hands-Free Android Automation:** Control WhatsApp drafts, SMS, speakerphone calls, alarms, timers, battery checks, hardware panels, flashlight, media playback, web search, and on-screen taps/typing/scrolling via Android Accessibility.
- **Live Screen Sharing & Camera Vision:** Android 14+ `MediaProjection` foreground service streams compressed JPEG frames into your active Gemini Live session, plus one-tap camera snapshots.
- **Safety & Anti-Theft Guard:** Built-in accelerometer motion + charger-unplug siren guard (with 3s arm grace period and notification Stop button) and locally stored **Emergency SOS** contact dialer.
- **Customizable Everything:** 8 bot modes, 8 Gemini Live voices with pitch & speed sliders, Orb Studio with live preview, Light & Dark modes, and dedicated single-page Settings screens.

---

## Key Features

### Voice & AI Studio
| Feature | Details |
| :--- | :--- |
| **8 Bot Modes** | **`celaeno.ai` (All-in-One combined mode)** · `max mode` · `nova mode` · `mj empathy` · `eleven voice` · `dev copilot` · `study tutor` · `live translator` |
| **8 Built-in Voices** | `Aoede`, `Charon`, `Kore`, `Fenrir`, `Puck`, `Leda`, `Orus`, `Zephyr` with **all / female / male** filters and live audio previews |
| **Pitch & Speed Control** | Real hardware sliders via `AudioTrack.playbackParams` (`0.70x–1.30x` pitch · `0.75x–1.35x` speed) |
| **Speaking Tones** | `warm` · `professional` · `concise` · `playful` · `calm` |
| **Personalization** | Set **what celaeno.ai should call you**, choose from **10 languages** (`auto`, `english`, `hindi`, `hinglish`, `spanish`, `french`, `german`, `japanese`, `bengali`, `assamese`), and add custom instructions |
| **Model Selector** | Switch between `gemini-3.1-flash-live-preview`, `gemini-2.5-flash-native-audio-preview-09-2025`, and `gemini-2.0-flash-live-001` |

### Android Automation Tools
| Category | Tools |
| :--- | :--- |
| **Messaging & Calls** | `send_whatsapp` (pre-filled draft), `send_sms` (SMS composer), `call_contact` (supports `speaker=true`) |
| **System & Hardware** | `check_battery`, `open_system_panel` (Wi-Fi, Bluetooth, brightness, sound, airplane, battery, location), `set_volume`, `set_flashlight`, `media_control` |
| **Clock & Web** | `set_alarm`, `set_timer`, `open_app`, `open_url`, `web_search` |
| **Screen Control** | `inspect_screen`, `tap`, `type_text`, `scroll`, `press_key`, `wait` *(via opt-in AccessibilityService; banking/wallet/password apps blocked)* |
| **Safety** | `trigger_sos` (opens dialer for local SOS contact or `112`), `AntiTheftGuardService` (motion & unplug alarm) |

### Visual Polish & UX
- **Blueprint Grid + Spotlight Backdrop** with raised glass cards and glowing live status badge (`● GEMINI VOICE ACTIVE`)
- **4-Button Quick Dock** right on the Home screen: **screen** · **camera** · **guard** · **sos**
- **Recent Automations Panel** displaying live tool executions with emerald/cyan/amber status indicators
- **Orb Studio:** Live animated 3D Fibonacci dot-sphere preview with style (`spectrum`, `brand blue`, `monochrome`, `aurora`), size, rotation speed, dot density, and reactive pulse controls
- **Light & Dark Modes:** Built around the `celaeno.ai` logo palette (`#F9F9F9` / `#2078C4` light · `#0B121D` / `#4BA3E3` dark + 14-stop rainbow wave spectrum)
- **Dedicated Settings Pages:** `api key`, `voice`, `bots & personas`, `orb studio`, `safety & sos`, `permissions`, `phone control`, and `about`

---

## Technical Details & Android SDK Specs

| Property | Value |
| :--- | :--- |
| **App Name** | `celaeno.ai` |
| **Package / Application ID** | `com.celaeno.ai` |
| **Version** | `1.0` (`versionCode = 1`) |
| **minSdk** | `26` (Android 8.0 Oreo) |
| **targetSdk** | `34` (Android 14) |
| **compileSdk** | `35` (Android 15) |
| **Language** | Kotlin `2.0.20` |
| **UI Framework** | Jetpack Compose (BOM `2024.10.00`, Material 3) |
| **Android Gradle Plugin** | `8.7.2` |
| **Gradle Wrapper** | `8.9` |
| **JDK** | Java `17` (Temurin / OpenJDK 17) |
| **Networking** | OkHttp `4.12.0` (WebSocket) |
| **JSON** | Gson `2.11.0` |
| **Concurrency** | Kotlinx Coroutines Android `1.8.1` |
| **Security** | AndroidX `security-crypto:1.1.0-alpha06` (`EncryptedSharedPreferences`) |
| **Offline Wake Word** | Vosk Android `0.3.75` + JNA `5.18.1` (bundled `model-en-us`) |
| **APK Size (Debug)** | `~117 MB` (includes bundled offline Vosk speech model & multi-ABI native libs) |

### Architecture

```mermaid
flowchart TD
    UI["MainActivity (Jetpack Compose)"] --> HOME["HomeScreen (Grid + Orb + Dock + Activity Cards)"]
    UI --> SET["SettingsScreen (Dedicated-Page Hub)"]
    SET --> API["AiConfigScreen (Encrypted Key + Model + Language)"]
    SET --> VOICE["VoicePickerScreen (Name + Pitch/Speed + Filter)"]
    SET --> BOTS["BotsScreen (8 Personas)"]
    SET --> ORB["OrbSettingsScreen (Live Preview & Controls)"]
    SET --> SAFE["SafetyScreen (Anti-Theft Guard + SOS)"]
    SET --> PERM["PermissionsScreen (9 Live Permissions)"]
    SET --> ABOUT["AboutScreen (Details + Links + GitHub Badge)"]

    CTRL["JarvisController"] --> PREFS["JarvisPreferences (EncryptedSharedPreferences)"]
    CTRL --> WAKE["WakeWordEngine (Vosk 16kHz Offline)"]
    CTRL --> LIVE["LiveVoiceSession (Gemini Live WS + Vision)"]
    CTRL --> SCREEN["ScreenShareService (MediaProjection JPEG Stream)"]
    CTRL --> GUARD["AntiTheftGuardService (Motion + Unplug Siren)"]
    LIVE --> TOOLS["ToolDispatcher (Direct Tools + Accessibility)"]
```

---

## Download & Install

1. Download the latest APK from **[Releases](https://github.com/buildsbydipankar/celaeno-ai/releases/latest)**.
2. Install `celaeno.ai-v1.0.0-debug.apk` on any Android 8.0+ device.
3. Open **settings → api key**, paste your **Google AI (Gemini) API key** (from [Google AI Studio](https://aistudio.google.com/apikey)), tap **test**, and **save key**.
4. *(Optional for hands-free phone control on Android 13+ sideloaded APKs):*
   - Open **settings → phone control → app info** → tap `⋮` → **Allow restricted settings**.
   - Return and open **Accessibility** → enable **celaeno.ai**.

> **Wake-word note:** The bundled offline Vosk `model-en-us` dictionary currently listens for `"hey jarvis"`, `"ok jarvis"`, or `"jarvis"` (or you can simply tap the orb anytime to start talking).

---

## Permissions Explained

All permissions are optional except Microphone (for voice). Manage every permission from **settings → permissions**:

| Permission | Why It's Used |
| :--- | :--- |
| `RECORD_AUDIO` / `FOREGROUND_SERVICE_MICROPHONE` | Voice conversations & offline wake-word listening |
| `INTERNET` | Direct WebSocket connection to Gemini Live API |
| `POST_NOTIFICATIONS` | Foreground service controls for listening, sharing, & guard alerts |
| `CAMERA` | Optional one-tap camera snapshot sent to live session |
| `FOREGROUND_SERVICE_MEDIA_PROJECTION` | Optional live screen sharing to Gemini Live |
| `FOREGROUND_SERVICE_SPECIAL_USE` | Anti-Theft motion & charger-unplug siren guard |
| `READ_CONTACTS` / `CALL_PHONE` | Voice-command calling by contact name (with confirmation safety) |
| `SYSTEM_ALERT_WINDOW` | Optional overlay permission |
| `AccessibilityService` | Opt-in screen reading, tapping, typing & scrolling (financial/password apps blocked) |

---

## Build From Source

```bash
git clone https://github.com/buildsbydipankar/celaeno-ai.git
cd celaeno-ai
```

Create a `local.properties` file pointing to your Android SDK (with API 35 installed):

```properties
sdk.dir=/path/to/your/android-sdk
```

Build the debug APK with JDK 17:

```bash
# Linux / macOS
./gradlew assembleDebug

# Windows (PowerShell)
.\gradlew.bat assembleDebug
```

Output APK: `app/build/outputs/apk/debug/app-debug.apk`

---

## More Visuals

<details>
<summary>View Light & Dark Classic Layout Preview</summary>
<p align="center">
  <img src="docs/ui-preview-v1.png" alt="Light & Dark Theme Comparison" width="100%">
</p>
</details>

---

## License

Licensed under the [MIT License](LICENSE).

<div align="center">

<br>

**Made with ❤️ by**
[![buildsbydipankar](https://img.shields.io/badge/buildsbydipankar-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/buildsbydipankar)
[![Instagram](https://img.shields.io/badge/@buildsbydipankar-E4405F?style=for-the-badge&logo=instagram&logoColor=white)](https://www.instagram.com/buildsbydipankar/)
[![Portfolio](https://img.shields.io/badge/dipankar.kesug.com-2078C4?style=for-the-badge&logo=googlechrome&logoColor=white)](https://dipankar.kesug.com/)

</div>
