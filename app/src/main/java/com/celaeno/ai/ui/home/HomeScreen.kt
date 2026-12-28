package com.celaeno.ai.ui.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.celaeno.ai.data.JarvisConstants
import com.celaeno.ai.tools.ToolDispatcher
import com.celaeno.ai.ui.orb.JarvisOrb
import com.celaeno.ai.ui.orb.OrbState
import com.celaeno.ai.ui.settings.CelaenoGridBackground
import com.celaeno.ai.ui.settings.CelaenoLogo
import com.celaeno.ai.ui.settings.CelaenoSpectrumBar
import com.celaeno.ai.ui.settings.CelaenoStatusBadge
import com.celaeno.ai.ui.theme.JarvisTypography
import com.celaeno.ai.ui.theme.LocalJarvisPalette

/**
 * Nova / MAX v4.8-inspired Home screen adapted to celaeno.ai's palette:
 * - Subtle blueprint grid + top radial spotlight backdrop
 * - Glowing live status pill + raised settings pill
 * - Living 3D Fibonacci orb with active bot tag
 * - 4-button Android automation dock (screen share, camera, guard, sos)
 * - Stacked inset command activity cards showing real live tool executions
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    orbState: OrbState,
    audioLevel: Float,
    hasApiKey: Boolean,
    selectedBotId: String,
    orbStyle: String,
    orbSize: String,
    orbSpeed: String,
    orbDensity: String,
    orbPulse: Boolean,
    isScreenSharing: Boolean,
    isGuardArmed: Boolean,
    isGuardAlarming: Boolean,
    recentActions: List<ToolDispatcher.AuditEntry>,
    transientError: String?,
    onOrbTap: () -> Unit,
    onToggleScreenShare: () -> Unit,
    onCameraSnap: () -> Unit,
    onToggleGuard: () -> Unit,
    onTriggerSos: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val palette = LocalJarvisPalette.current
    val scrollState = rememberScrollState()

    var debugVisible by remember { mutableStateOf(false) }
    var debugState by remember { mutableStateOf<OrbState?>(null) }
    var debugAudio by remember { mutableFloatStateOf(0.4f) }
    var debugPulseOverride by remember { mutableStateOf<Boolean?>(null) }

    val effectiveState = debugState ?: orbState
    val effectiveAudio = if (debugState != null) debugAudio else audioLevel
    val effectivePulse = debugPulseOverride ?: orbPulse

    val orbDp = when (orbSize) {
        "small" -> 185.dp
        "large" -> 255.dp
        else -> 220.dp
    }

    val activeBot = remember(selectedBotId) { JarvisConstants.botById(selectedBotId) }

    val emerald = Color(0xFF10B981)
    val cyan = Color(0xFF06B6D4)
    val amber = Color(0xFFF59E0B)
    val danger = Color(0xFFEB442F)

    val badgeLabel = when {
        isGuardAlarming -> "GUARD ALERT"
        !hasApiKey -> "API KEY NEEDED"
        isScreenSharing -> "LIVE + SCREEN"
        effectiveState == OrbState.STANDBY -> "GEMINI READY"
        else -> "GEMINI VOICE ACTIVE"
    }
    val badgeDot = when {
        isGuardAlarming -> danger
        !hasApiKey -> amber
        isScreenSharing -> cyan
        effectiveState == OrbState.STANDBY -> palette.accent
        else -> emerald
    }

    val statusText = when {
        !transientError.isNullOrBlank() -> transientError
        debugState != null -> effectiveState.statusLabel()
        !hasApiKey -> "tap settings → api key to start"
        isGuardAlarming -> "motion / unplug alert active"
        isScreenSharing -> "${effectiveState.statusLabel()} · sharing screen"
        else -> "${effectiveState.statusLabel()} · tap orb to talk"
    }

    CelaenoGridBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: logo + settings pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CelaenoLogo(height = 28.dp)

                Text(
                    text = "settings",
                    style = JarvisTypography.statusMono,
                    color = palette.accent,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(palette.surface.copy(alpha = if (palette.isDark) 0.90f else 0.96f))
                        .border(1.dp, palette.divider, RoundedCornerShape(50))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onOpenSettings
                        )
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Status & active bot pill strip (inspired by MAX v4.8 top bar)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CelaenoStatusBadge(label = badgeLabel, dotColor = badgeDot)
                Text(
                    text = activeBot.name.uppercase(),
                    style = JarvisTypography.statusMono.copy(fontSize = 10.sp, letterSpacing = 1.4.sp),
                    color = palette.secondary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(palette.surface.copy(alpha = if (palette.isDark) 0.72f else 0.90f))
                        .border(1.dp, palette.divider, RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Living orb stage
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                JarvisOrb(
                    state = effectiveState,
                    audioLevel = effectiveAudio,
                    pulseEnabled = effectivePulse,
                    orbStyle = orbStyle,
                    orbSpeed = orbSpeed,
                    orbDensity = orbDensity,
                    size = orbDp,
                    onClick = onOrbTap
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = statusText,
                style = JarvisTypography.statusMono,
                color = if (!transientError.isNullOrBlank() || !hasApiKey || isGuardAlarming) {
                    if (isGuardAlarming) danger else palette.accent
                } else {
                    palette.secondary
                },
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .combinedClickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                        onLongClick = {
                            debugVisible = !debugVisible
                            if (!debugVisible) {
                                debugState = null
                                debugPulseOverride = null
                            }
                        }
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 4-button Android Automation Dock (raised pill controls)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DockActionButton(
                    label = if (isScreenSharing) "stop" else "screen",
                    active = isScreenSharing,
                    activeColor = cyan,
                    modifier = Modifier.weight(1f),
                    onClick = onToggleScreenShare
                )
                DockActionButton(
                    label = "camera",
                    active = false,
                    activeColor = palette.accent,
                    modifier = Modifier.weight(1f),
                    onClick = onCameraSnap
                )
                DockActionButton(
                    label = if (isGuardAlarming) "stop!" else if (isGuardArmed) "armed" else "guard",
                    active = isGuardArmed || isGuardAlarming,
                    activeColor = if (isGuardAlarming) danger else emerald,
                    modifier = Modifier.weight(1f),
                    onClick = onToggleGuard
                )
                DockActionButton(
                    label = "sos",
                    active = false,
                    activeColor = danger,
                    borderTint = danger.copy(alpha = 0.45f),
                    textTint = danger,
                    modifier = Modifier.weight(1f),
                    onClick = onTriggerSos
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // MAX v4.8-style stacked inset live command / automation cards
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.surface.copy(alpha = if (palette.isDark) 0.88f else 0.96f))
                    .border(1.dp, palette.divider, RoundedCornerShape(16.dp))
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (recentActions.isEmpty()) "QUICK VOICE COMMANDS" else "RECENT AUTOMATIONS",
                        style = JarvisTypography.statusMono.copy(fontSize = 10.sp, letterSpacing = 1.4.sp),
                        color = palette.secondary
                    )
                    Text(
                        text = "v1.0",
                        style = JarvisTypography.statusMono.copy(fontSize = 10.sp),
                        color = palette.accent
                    )
                }

                if (recentActions.isEmpty()) {
                    InsetCommandCard(
                        dotColor = emerald,
                        title = "WhatsApp & SMS",
                        subtitle = "\"Send WhatsApp to Mom saying I'm home\""
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    InsetCommandCard(
                        dotColor = cyan,
                        title = "Screen & Hardware",
                        subtitle = "\"Check battery\" · \"Open Wi-Fi panel\" · \"Flashlight on\""
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    InsetCommandCard(
                        dotColor = amber,
                        title = "Calls & Safety",
                        subtitle = "\"Call Amit on speaker\" · \"Open SOS dialer\""
                    )
                } else {
                    recentActions.take(3).forEachIndexed { idx, entry ->
                        if (idx > 0) Spacer(modifier = Modifier.height(8.dp))
                        val col = if (entry.ok) emerald else amber
                        InsetCommandCard(
                            dotColor = col,
                            title = entry.tool.replace('_', ' '),
                            subtitle = (if (entry.ok) "✓ " else "! ") + entry.summary
                        )
                    }
                }
            }

            if (debugVisible) {
                Spacer(modifier = Modifier.height(14.dp))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        OrbState.entries.forEach { stateOption ->
                            val selected = effectiveState == stateOption
                            Text(
                                text = stateOption.statusLabel(),
                                style = JarvisTypography.statusMono,
                                color = if (selected) palette.accent else palette.secondary,
                                modifier = Modifier
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        debugState = if (debugState == stateOption) null else stateOption
                                    }
                                    .padding(vertical = 4.dp)
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Slider(
                            value = debugAudio,
                            onValueChange = { debugAudio = it },
                            colors = SliderDefaults.colors(
                                thumbColor = palette.accent,
                                activeTrackColor = palette.accent,
                                inactiveTrackColor = palette.divider
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = if (effectivePulse) "pulse:on" else "pulse:off",
                            style = JarvisTypography.statusMono,
                            color = palette.accent,
                            modifier = Modifier
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { debugPulseOverride = !effectivePulse }
                                .padding(start = 10.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            CelaenoSpectrumBar(
                modifier = Modifier.fillMaxWidth(0.55f),
                height = 3.dp
            )

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun DockActionButton(
    label: String,
    active: Boolean,
    activeColor: Color,
    borderTint: Color? = null,
    textTint: Color? = null,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = LocalJarvisPalette.current
    val bg = if (active) activeColor else palette.surface.copy(alpha = if (palette.isDark) 0.90f else 0.96f)
    val border = when {
        active -> activeColor
        borderTint != null -> borderTint
        else -> palette.divider
    }
    val fg = when {
        active -> Color.White
        textTint != null -> textTint
        else -> palette.primary
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(10.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 11.dp, horizontal = 4.dp)
    ) {
        Text(
            text = label,
            style = JarvisTypography.statusMono.copy(fontSize = 10.sp, letterSpacing = 1.1.sp),
            color = fg,
            maxLines = 1
        )
    }
}

@Composable
private fun InsetCommandCard(
    dotColor: Color,
    title: String,
    subtitle: String
) {
    val palette = LocalJarvisPalette.current
    val insetBg = if (palette.isDark) Color(0xFF090D14) else Color(0xFFF3F6FA)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(insetBg)
            .border(1.dp, palette.divider, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = JarvisTypography.statusMono.copy(fontSize = 11.sp, letterSpacing = 0.8.sp),
                color = palette.primary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = JarvisTypography.bodyLight.copy(fontSize = 12.sp, lineHeight = 16.sp),
                color = palette.secondary
            )
        }
    }
}
