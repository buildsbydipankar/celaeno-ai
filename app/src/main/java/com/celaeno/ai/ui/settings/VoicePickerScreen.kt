package com.celaeno.ai.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.celaeno.ai.data.JarvisConstants
import com.celaeno.ai.data.JarvisPreferences
import com.celaeno.ai.live.VoicePreviewPlayer
import com.celaeno.ai.ui.theme.JarvisTypography
import com.celaeno.ai.ui.theme.LocalJarvisPalette
import java.util.Locale

/**
 * Dedicated Voice page: what the assistant should call the user, pitch & speed sliders,
 * speaking tone selector, and female/male voice filter + live preview.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VoicePickerScreen(
    prefs: JarvisPreferences,
    userName: String,
    selectedVoice: String,
    voicePitch: Float,
    voiceSpeed: Float,
    voicePersona: String,
    onSaveUserName: (String) -> Unit,
    onSelectVoice: (String) -> Unit,
    onPitchChange: (Float) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onSelectPersona: (String) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalJarvisPalette.current
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val previewPlayer = remember { VoicePreviewPlayer(context, prefs) }

    var playingVoice by remember { mutableStateOf<String?>(null) }
    var previewError by remember { mutableStateOf<String?>(null) }
    var nameDraft by remember(userName) { mutableStateOf(userName) }
    var genderFilter by remember { mutableStateOf("all") }

    val filteredVoices = remember(genderFilter) {
        when (genderFilter) {
            "female" -> JarvisConstants.ALL_VOICES.filter { it in JarvisConstants.FEMALE_VOICES }
            "male" -> JarvisConstants.ALL_VOICES.filter { it !in JarvisConstants.FEMALE_VOICES }
            else -> JarvisConstants.ALL_VOICES
        }
    }

    DisposableEffect(Unit) {
        onDispose { previewPlayer.stop() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .safeDrawingPadding()
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        SettingsTopBar(title = "voice", backLabel = "back", onBack = {
            onSaveUserName(nameDraft)
            onBack()
        })

        if (!previewError.isNullOrBlank()) {
            Text(
                text = previewError.orEmpty(),
                style = JarvisTypography.statusMono,
                color = palette.accent,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        // What should the assistant call the user?
        Text(
            text = "what should celaeno.ai call you?",
            style = JarvisTypography.statusMono,
            color = palette.secondary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(palette.surface)
                .border(1.dp, palette.divider, RoundedCornerShape(10.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            if (nameDraft.isEmpty()) {
                Text(
                    text = "e.g. Dipankar, Boss, Chief...",
                    style = JarvisTypography.bodyLight,
                    color = palette.secondary
                )
            }
            BasicTextField(
                value = nameDraft,
                onValueChange = {
                    nameDraft = it
                    onSaveUserName(it)
                },
                singleLine = true,
                textStyle = JarvisTypography.bodyLight.copy(color = palette.primary),
                cursorBrush = SolidColor(palette.accent),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Pitch & speed controls
        Text(
            text = "pitch & speed",
            style = JarvisTypography.statusMono,
            color = palette.secondary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(palette.surface)
                .border(1.dp, palette.divider, RoundedCornerShape(12.dp))
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "voice pitch", style = JarvisTypography.bodyLight, color = palette.primary)
                Text(
                    text = String.format(Locale.US, "%.2fx", voicePitch),
                    style = JarvisTypography.statusMono,
                    color = palette.accent
                )
            }
            Slider(
                value = voicePitch,
                onValueChange = onPitchChange,
                valueRange = 0.7f..1.3f,
                colors = SliderDefaults.colors(
                    thumbColor = palette.accent,
                    activeTrackColor = palette.accent,
                    inactiveTrackColor = palette.divider
                )
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "speaking speed", style = JarvisTypography.bodyLight, color = palette.primary)
                Text(
                    text = String.format(Locale.US, "%.2fx", voiceSpeed),
                    style = JarvisTypography.statusMono,
                    color = palette.accent
                )
            }
            Slider(
                value = voiceSpeed,
                onValueChange = onSpeedChange,
                valueRange = 0.75f..1.35f,
                colors = SliderDefaults.colors(
                    thumbColor = palette.accent,
                    activeTrackColor = palette.accent,
                    inactiveTrackColor = palette.divider
                )
            )

            Text(
                text = "reset pitch & speed",
                style = JarvisTypography.statusMono,
                color = palette.secondary,
                modifier = Modifier
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        onPitchChange(1.0f)
                        onSpeedChange(1.0f)
                    }
                    .padding(top = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(text = "speaking tone", style = JarvisTypography.statusMono, color = palette.secondary)
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            JarvisConstants.VOICE_PERSONAS.forEach { persona ->
                ChoiceChip(
                    label = persona.label,
                    selected = voicePersona == persona.id,
                    onClick = { onSelectPersona(persona.id) }
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Female / Male / All voice selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "voices", style = JarvisTypography.statusMono, color = palette.secondary)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("all", "female", "male").forEach { filter ->
                    ChoiceChip(
                        label = filter,
                        selected = genderFilter == filter,
                        onClick = { genderFilter = filter }
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(palette.surface)
                .border(1.dp, palette.divider, RoundedCornerShape(12.dp))
                .padding(horizontal = 16.dp)
        ) {
            filteredVoices.forEachIndexed { idx, voice ->
                val isSelected = voice.equals(selectedVoice, ignoreCase = true)
                val isPlaying = playingVoice == voice
                val desc = JarvisConstants.VOICE_DESCRIPTIONS[voice].orEmpty()

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onSelectVoice(voice) }
                        .padding(vertical = 15.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = voice.lowercase(),
                                style = JarvisTypography.bodyLight,
                                color = if (isSelected) palette.accent else palette.primary
                            )
                            if (isSelected) {
                                Text(
                                    text = "selected",
                                    style = JarvisTypography.statusMono,
                                    color = palette.accent
                                )
                            }
                        }
                        if (desc.isNotBlank()) {
                            Text(
                                text = desc,
                                style = JarvisTypography.statusMono,
                                color = palette.secondary
                            )
                        }
                    }

                    Text(
                        text = if (isPlaying) "stop" else "play",
                        style = JarvisTypography.statusMono,
                        color = palette.accent,
                        modifier = Modifier
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                previewError = null
                                if (isPlaying) {
                                    previewPlayer.stop()
                                    playingVoice = null
                                } else {
                                    onSelectVoice(voice)
                                    previewPlayer.playPreview(
                                        voiceName = voice,
                                        onState = { playingVoice = it },
                                        onError = { previewError = it }
                                    )
                                }
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                if (idx != filteredVoices.lastIndex) HairlineDivider()
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
