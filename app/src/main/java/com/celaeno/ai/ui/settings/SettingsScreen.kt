package com.celaeno.ai.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.celaeno.ai.data.JarvisConstants
import com.celaeno.ai.service.JarvisAccessibilityService
import com.celaeno.ai.ui.theme.JarvisTypography
import com.celaeno.ai.ui.theme.LocalJarvisPalette
import java.util.Locale

/**
 * Clean celaeno.ai Settings hub where API Key, Voice, Bots, Orb Studio,
 * Permissions, Phone Control, and About each open their own dedicated page.
 */
@Composable
fun SettingsScreen(
    maskedApiKey: String,
    selectedBotId: String,
    selectedVoice: String,
    voicePitch: Float,
    wakeWordEnabled: Boolean,
    isDarkTheme: Boolean,
    orbStyle: String,
    isScreenSharing: Boolean,
    screenShareIntervalSec: Int,
    onBack: () -> Unit,
    onOpenAiConfig: () -> Unit,
    onOpenBots: () -> Unit,
    onOpenVoicePicker: () -> Unit,
    onToggleWakeWord: (Boolean) -> Unit,
    onOpenOrbSettings: () -> Unit,
    onToggleScreenShare: () -> Unit,
    onCycleScreenShareInterval: () -> Unit,
    onToggleTheme: (Boolean) -> Unit,
    onOpenPermissions: () -> Unit,
    onOpenSafety: () -> Unit,
    onOpenPhoneControlExplainer: () -> Unit,
    onOpenAbout: () -> Unit
) {
    val palette = LocalJarvisPalette.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scrollState = rememberScrollState()

    var accessibilityOn by remember {
        mutableStateOf(JarvisAccessibilityService.isEnabled(context))
    }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                accessibilityOn = JarvisAccessibilityService.isEnabled(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val activeBot = remember(selectedBotId) { JarvisConstants.botById(selectedBotId) }
    val voiceSummary = String.format(Locale.US, "%s · %.1fx", selectedVoice.lowercase(), voicePitch)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .safeDrawingPadding()
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        SettingsTopBar(title = "settings", backLabel = "done", onBack = onBack)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 14.dp),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CelaenoLogo(height = 36.dp)
        }

        CelaenoSpectrumBar(modifier = Modifier.fillMaxWidth(), height = 3.dp)

        Spacer(modifier = Modifier.height(22.dp))

        // ASSISTANT
        SectionHeader("assistant")
        SettingsCard {
            SettingsActionRow(
                label = "api key",
                value = maskedApiKey,
                onClick = onOpenAiConfig
            )
            HairlineDivider()
            SettingsActionRow(
                label = "voice",
                value = voiceSummary,
                onClick = onOpenVoicePicker
            )
            HairlineDivider()
            SettingsActionRow(
                label = "bots & personas",
                value = activeBot.name,
                onClick = onOpenBots
            )
            HairlineDivider()
            SettingsToggleRow(
                label = "wake word",
                checked = wakeWordEnabled,
                stateLabel = if (wakeWordEnabled) "on" else "off",
                onCheckedChange = onToggleWakeWord
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        // EXPERIENCE
        SectionHeader("experience")
        SettingsCard {
            SettingsActionRow(
                label = "orb studio",
                value = orbStyle.replace('_', ' '),
                onClick = onOpenOrbSettings
            )
            HairlineDivider()
            SettingsToggleRow(
                label = "screen sharing",
                checked = isScreenSharing,
                stateLabel = if (isScreenSharing) "live" else "off",
                onCheckedChange = { onToggleScreenShare() }
            )
            HairlineDivider()
            SettingsActionRow(
                label = "share frame rate",
                value = "every ${screenShareIntervalSec}s",
                onClick = onCycleScreenShareInterval
            )
            HairlineDivider()
            SettingsToggleRow(
                label = "dark mode",
                checked = isDarkTheme,
                stateLabel = if (isDarkTheme) "on" else "off",
                onCheckedChange = onToggleTheme
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        // SYSTEM & ABOUT
        SectionHeader("system")
        SettingsCard {
            SettingsActionRow(
                label = "safety & sos",
                value = "guard",
                onClick = onOpenSafety
            )
            HairlineDivider()
            SettingsActionRow(
                label = "permissions",
                value = "manage",
                onClick = onOpenPermissions
            )
            HairlineDivider()
            SettingsActionRow(
                label = "phone control",
                value = if (accessibilityOn) "on" else "off",
                onClick = onOpenPhoneControlExplainer
            )
            HairlineDivider()
            SettingsActionRow(
                label = "about",
                value = "celaeno.ai",
                onClick = onOpenAbout
            )
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}

@Composable
private fun SectionHeader(title: String) {
    val palette = LocalJarvisPalette.current
    Text(
        text = title,
        style = JarvisTypography.statusMono,
        color = palette.secondary,
        modifier = Modifier.padding(bottom = 10.dp)
    )
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    val palette = LocalJarvisPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(palette.surface)
            .border(1.dp, palette.divider, RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 2.dp)
    ) {
        content()
    }
}

@Composable
private fun SettingsToggleRow(
    label: String,
    checked: Boolean,
    stateLabel: String,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalJarvisPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onCheckedChange(!checked) }
            .padding(vertical = 17.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = JarvisTypography.bodyLight,
            color = palette.primary
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stateLabel,
                style = JarvisTypography.statusMono,
                color = if (checked) palette.accent else palette.secondary
            )
            MonochromeSwitch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
    }
}

@Composable
private fun SettingsActionRow(
    label: String,
    value: String,
    onClick: () -> Unit
) {
    val palette = LocalJarvisPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = JarvisTypography.bodyLight,
            color = palette.primary
        )
        Text(
            text = value,
            style = JarvisTypography.statusMono,
            color = palette.accent,
            modifier = Modifier.padding(start = 12.dp)
        )
    }
}
