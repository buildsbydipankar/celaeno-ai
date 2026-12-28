package com.celaeno.ai

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.celaeno.ai.data.JarvisConstants
import com.celaeno.ai.service.AntiTheftGuardService
import com.celaeno.ai.service.JarvisController
import com.celaeno.ai.service.ScreenShareService
import com.celaeno.ai.ui.home.HomeScreen
import com.celaeno.ai.ui.settings.AboutScreen
import com.celaeno.ai.ui.settings.AccessibilityExplainerView
import com.celaeno.ai.ui.settings.AiConfigScreen
import com.celaeno.ai.ui.settings.BotsScreen
import com.celaeno.ai.ui.settings.OrbSettingsScreen
import com.celaeno.ai.ui.settings.PermissionsScreen
import com.celaeno.ai.ui.settings.SafetyScreen
import com.celaeno.ai.ui.settings.SettingsScreen
import com.celaeno.ai.ui.settings.VoicePickerScreen
import com.celaeno.ai.ui.theme.JarvisTheme
import com.celaeno.ai.ui.theme.JarvisTypography
import com.celaeno.ai.ui.theme.LocalJarvisPalette
import java.io.ByteArrayOutputStream

class MainActivity : ComponentActivity() {

    private enum class Route {
        HOME,
        SETTINGS,
        AI_CONFIG,
        BOTS,
        VOICE_PICKER,
        ORB_SETTINGS,
        PERMISSIONS,
        SAFETY,
        ACCESSIBILITY_EXPLAINER,
        ABOUT
    }

    private lateinit var controller: JarvisController
    private var showBatteryPrompt by mutableStateOf(false)

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        controller.syncWakeWordServiceState()
        maybeShowBatteryPrompt()
    }

    private val screenShareLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data
        if (result.resultCode == Activity.RESULT_OK && data != null) {
            ScreenShareService.start(this, result.resultCode, data)
        }
    }

    private val cameraSnapLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            val out = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 70, out)
            controller.sendVisionFrame(out.toByteArray())
        }
    }

    private val cameraPermForSnapLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            runCatching { cameraSnapLauncher.launch(null) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        controller = JarvisController.getInstance(applicationContext)
        requestStartupPermissions()

        setContent {
            val isDark by controller.prefs.isDarkThemeFlow.collectAsState()
            val orbState by controller.orbState.collectAsState()
            val audioLevel by controller.audioLevel.collectAsState()
            val hasApiKey by controller.prefs.hasApiKeyFlow.collectAsState()
            val maskedKey by controller.prefs.maskedApiKeyFlow.collectAsState()
            val userName by controller.prefs.userNameFlow.collectAsState()
            val language by controller.prefs.languageFlow.collectAsState()
            val aiModel by controller.prefs.aiModelFlow.collectAsState()
            val customInstructions by controller.prefs.customInstructionsFlow.collectAsState()
            val silenceTimeoutSec by controller.prefs.silenceTimeoutSecFlow.collectAsState()
            val selectedBotId by controller.prefs.selectedBotFlow.collectAsState()
            val selectedVoice by controller.prefs.voiceFlow.collectAsState()
            val voicePitch by controller.prefs.voicePitchFlow.collectAsState()
            val voiceSpeed by controller.prefs.voiceSpeedFlow.collectAsState()
            val voicePersona by controller.prefs.voicePersonaFlow.collectAsState()
            val wakeWordEnabled by controller.prefs.wakeWordEnabledFlow.collectAsState()
            val orbStyle by controller.prefs.orbStyleFlow.collectAsState()
            val orbSize by controller.prefs.orbSizeFlow.collectAsState()
            val orbSpeed by controller.prefs.orbSpeedFlow.collectAsState()
            val orbDensity by controller.prefs.orbDensityFlow.collectAsState()
            val orbPulse by controller.prefs.orbPulseFlow.collectAsState()
            val screenShareIntervalSec by controller.prefs.screenShareIntervalSecFlow.collectAsState()
            val isScreenSharing by ScreenShareService.isSharingFlow.collectAsState()
            val isGuardArmed by AntiTheftGuardService.isArmedFlow.collectAsState()
            val isGuardAlarming by AntiTheftGuardService.isAlarmingFlow.collectAsState()
            val guardStatusText by AntiTheftGuardService.lastReasonFlow.collectAsState()
            val sosName by controller.prefs.sosNameFlow.collectAsState()
            val sosNumber by controller.prefs.sosNumberFlow.collectAsState()
            val recentActions by controller.recentActions.collectAsState()
            val transientError by controller.transientError.collectAsState()

            var route by remember { mutableStateOf(Route.HOME) }
            var accessibilityReturnRoute by remember { mutableStateOf(Route.SETTINGS) }

            BackHandler(enabled = route != Route.HOME) {
                route = when (route) {
                    Route.ACCESSIBILITY_EXPLAINER -> accessibilityReturnRoute
                    Route.AI_CONFIG,
                    Route.BOTS,
                    Route.VOICE_PICKER,
                    Route.ORB_SETTINGS,
                    Route.PERMISSIONS,
                    Route.SAFETY,
                    Route.ABOUT -> Route.SETTINGS
                    Route.SETTINGS -> Route.HOME
                    Route.HOME -> Route.HOME
                }
            }

            JarvisTheme(isDark = isDark) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AnimatedContent(
                        targetState = route,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(220)) togetherWith
                                fadeOut(animationSpec = tween(180))
                        },
                        label = "celaeno_nav"
                    ) { currentRoute ->
                        when (currentRoute) {
                            Route.HOME -> HomeScreen(
                                orbState = orbState,
                                audioLevel = audioLevel,
                                hasApiKey = hasApiKey,
                                selectedBotId = selectedBotId,
                                orbStyle = orbStyle,
                                orbSize = orbSize,
                                orbSpeed = orbSpeed,
                                orbDensity = orbDensity,
                                orbPulse = orbPulse,
                                isScreenSharing = isScreenSharing,
                                isGuardArmed = isGuardArmed,
                                isGuardAlarming = isGuardAlarming,
                                recentActions = recentActions,
                                transientError = transientError,
                                onOrbTap = { controller.toggleManualSession() },
                                onToggleScreenShare = {
                                    if (isScreenSharing) ScreenShareService.stop(this@MainActivity)
                                    else requestScreenShare()
                                },
                                onCameraSnap = { launchCameraSnap() },
                                onToggleGuard = {
                                    if (isGuardArmed || isGuardAlarming) AntiTheftGuardService.stop(this@MainActivity)
                                    else AntiTheftGuardService.start(this@MainActivity)
                                },
                                onTriggerSos = { controller.triggerSos() },
                                onOpenSettings = { route = Route.SETTINGS }
                            )

                            Route.SETTINGS -> SettingsScreen(
                                maskedApiKey = maskedKey,
                                selectedBotId = selectedBotId,
                                selectedVoice = selectedVoice,
                                voicePitch = voicePitch,
                                wakeWordEnabled = wakeWordEnabled,
                                isDarkTheme = isDark,
                                orbStyle = orbStyle,
                                isScreenSharing = isScreenSharing,
                                screenShareIntervalSec = screenShareIntervalSec,
                                onBack = { route = Route.HOME },
                                onOpenAiConfig = { route = Route.AI_CONFIG },
                                onOpenBots = { route = Route.BOTS },
                                onOpenVoicePicker = { route = Route.VOICE_PICKER },
                                onToggleWakeWord = { enabled ->
                                    controller.prefs.setWakeWordEnabled(enabled)
                                    controller.syncWakeWordServiceState()
                                },
                                onOpenOrbSettings = { route = Route.ORB_SETTINGS },
                                onToggleScreenShare = {
                                    if (isScreenSharing) ScreenShareService.stop(this@MainActivity)
                                    else requestScreenShare()
                                },
                                onCycleScreenShareInterval = {
                                    val list = JarvisConstants.SCREEN_SHARE_INTERVALS_SEC
                                    val nextIdx = (list.indexOf(screenShareIntervalSec) + 1) % list.size
                                    controller.prefs.setScreenShareIntervalSec(list[nextIdx])
                                },
                                onToggleTheme = { dark ->
                                    controller.prefs.setDarkTheme(dark)
                                },
                                onOpenPermissions = { route = Route.PERMISSIONS },
                                onOpenSafety = { route = Route.SAFETY },
                                onOpenPhoneControlExplainer = {
                                    accessibilityReturnRoute = Route.SETTINGS
                                    route = Route.ACCESSIBILITY_EXPLAINER
                                },
                                onOpenAbout = { route = Route.ABOUT }
                            )

                            Route.SAFETY -> SafetyScreen(
                                isGuardArmed = isGuardArmed,
                                isAlarming = isGuardAlarming,
                                guardStatusText = guardStatusText,
                                sosName = sosName,
                                sosNumber = sosNumber,
                                onToggleGuard = {
                                    if (isGuardArmed || isGuardAlarming) AntiTheftGuardService.stop(this@MainActivity)
                                    else AntiTheftGuardService.start(this@MainActivity)
                                },
                                onSaveSos = { n, num -> controller.prefs.setSosContact(n, num) },
                                onTriggerSos = { controller.triggerSos() },
                                onBack = { route = Route.SETTINGS }
                            )

                            Route.AI_CONFIG -> AiConfigScreen(
                                initialApiKey = controller.prefs.getApiKey().orEmpty(),
                                language = language,
                                aiModel = aiModel,
                                customInstructions = customInstructions,
                                silenceTimeoutSec = silenceTimeoutSec,
                                onSaveApiKey = { controller.prefs.setApiKey(it) },
                                onClearApiKey = { controller.prefs.clearApiKey() },
                                onSelectLanguage = { controller.prefs.setLanguage(it) },
                                onSelectModel = { controller.prefs.setAiModel(it) },
                                onSaveCustomInstructions = { controller.prefs.setCustomInstructions(it) },
                                onSelectSilenceTimeout = { controller.prefs.setSilenceTimeoutSec(it) },
                                onBack = { route = Route.SETTINGS }
                            )

                            Route.BOTS -> BotsScreen(
                                selectedBotId = selectedBotId,
                                onSelectBot = { controller.prefs.setSelectedBotId(it) },
                                onBack = { route = Route.SETTINGS }
                            )

                            Route.VOICE_PICKER -> VoicePickerScreen(
                                prefs = controller.prefs,
                                userName = userName,
                                selectedVoice = selectedVoice,
                                voicePitch = voicePitch,
                                voiceSpeed = voiceSpeed,
                                voicePersona = voicePersona,
                                onSaveUserName = { controller.prefs.setUserName(it) },
                                onSelectVoice = { controller.prefs.setVoice(it) },
                                onPitchChange = { p ->
                                    controller.prefs.setVoicePitch(p)
                                    controller.updateVoicePlaybackParams(p, voiceSpeed)
                                },
                                onSpeedChange = { s ->
                                    controller.prefs.setVoiceSpeed(s)
                                    controller.updateVoicePlaybackParams(voicePitch, s)
                                },
                                onSelectPersona = { controller.prefs.setVoicePersona(it) },
                                onBack = { route = Route.SETTINGS }
                            )

                            Route.ABOUT -> AboutScreen(
                                onBack = { route = Route.SETTINGS }
                            )

                            Route.ORB_SETTINGS -> OrbSettingsScreen(
                                orbStyle = orbStyle,
                                orbSize = orbSize,
                                orbSpeed = orbSpeed,
                                orbDensity = orbDensity,
                                orbPulse = orbPulse,
                                onSelectStyle = { controller.prefs.setOrbStyle(it) },
                                onSelectSize = { controller.prefs.setOrbSize(it) },
                                onSelectSpeed = { controller.prefs.setOrbSpeed(it) },
                                onSelectDensity = { controller.prefs.setOrbDensity(it) },
                                onTogglePulse = { controller.prefs.setOrbPulseEnabled(it) },
                                onBack = { route = Route.SETTINGS }
                            )

                            Route.PERMISSIONS -> PermissionsScreen(
                                isScreenSharing = isScreenSharing,
                                onRequestScreenShare = { requestScreenShare() },
                                onStopScreenShare = { ScreenShareService.stop(this@MainActivity) },
                                onOpenAccessibilityExplainer = {
                                    accessibilityReturnRoute = Route.PERMISSIONS
                                    route = Route.ACCESSIBILITY_EXPLAINER
                                },
                                onBack = { route = Route.SETTINGS }
                            )

                            Route.ACCESSIBILITY_EXPLAINER -> AccessibilityExplainerView(
                                onBack = { route = accessibilityReturnRoute }
                            )
                        }
                    }

                    if (showBatteryPrompt) {
                        BatteryExemptionOverlay(
                            onAllow = {
                                controller.prefs.markBatteryPromptShown()
                                showBatteryPrompt = false
                                openBatteryExemptionSettings()
                            },
                            onDismiss = {
                                controller.prefs.markBatteryPromptShown()
                                showBatteryPrompt = false
                            }
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        controller.syncWakeWordServiceState()
    }

    private fun requestScreenShare() {
        val mgr = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        runCatching { screenShareLauncher.launch(mgr.createScreenCaptureIntent()) }
    }

    private fun launchCameraSnap() {
        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            runCatching { cameraSnapLauncher.launch(null) }
        } else {
            cameraPermForSnapLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun requestStartupPermissions() {
        val needed = mutableListOf(Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            needed.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        val missing = needed.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isEmpty()) {
            controller.syncWakeWordServiceState()
            maybeShowBatteryPrompt()
        } else {
            permissionLauncher.launch(missing.toTypedArray())
        }
    }

    private fun maybeShowBatteryPrompt() {
        if (!controller.prefs.isWakeWordEnabled() || controller.prefs.hasShownBatteryPrompt()) {
            return
        }
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        if (!pm.isIgnoringBatteryOptimizations(packageName)) {
            showBatteryPrompt = true
        } else {
            controller.prefs.markBatteryPromptShown()
        }
    }

    @SuppressLint("BatteryLife")
    private fun openBatteryExemptionSettings() {
        val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
            data = Uri.parse("package:$packageName")
        }
        runCatching { startActivity(intent) }.onFailure {
            runCatching { startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) }
        }
    }
}

@Composable
private fun BatteryExemptionOverlay(
    onAllow: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalJarvisPalette.current
    val onePx = with(LocalDensity.current) { 1.toDp() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background.copy(alpha = 0.88f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.background)
                .border(onePx, palette.divider)
                .padding(22.dp)
        ) {
            Text(
                text = "background wake word",
                style = JarvisTypography.statusMono,
                color = palette.accent
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Allow unrestricted battery use so celaeno.ai can keep listening for \"hey jarvis\" when the screen is off.",
                style = JarvisTypography.bodyLight,
                color = palette.secondary
            )
            Spacer(modifier = Modifier.height(22.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "later",
                    style = JarvisTypography.statusMono,
                    color = palette.secondary,
                    modifier = Modifier
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onDismiss
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
                Text(
                    text = "allow",
                    style = JarvisTypography.statusMono,
                    color = palette.accent,
                    modifier = Modifier
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onAllow
                        )
                        .padding(start = 12.dp, top = 6.dp, bottom = 6.dp)
                )
            }
        }
    }
}
