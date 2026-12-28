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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.celaeno.ai.data.JarvisConstants
import com.celaeno.ai.live.GeminiLiveClient
import com.celaeno.ai.ui.theme.JarvisTypography
import com.celaeno.ai.ui.theme.LocalJarvisPalette
import kotlinx.coroutines.launch

/**
 * Single dedicated API Key & AI Configuration page:
 * Inline encrypted Gemini API key entry (show/hide, paste, clear, test, save),
 * model selector, language, silence timeout, and custom instructions.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiConfigScreen(
    initialApiKey: String,
    language: String,
    aiModel: String,
    customInstructions: String,
    silenceTimeoutSec: Int,
    onSaveApiKey: (String) -> Unit,
    onClearApiKey: () -> Unit,
    onSelectLanguage: (String) -> Unit,
    onSelectModel: (String) -> Unit,
    onSaveCustomInstructions: (String) -> Unit,
    onSelectSilenceTimeout: (Int) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalJarvisPalette.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var keyDraft by remember(initialApiKey) { mutableStateOf(initialApiKey) }
    var revealKey by remember { mutableStateOf(false) }
    var testStatus by remember { mutableStateOf<String?>(null) }
    var testing by remember { mutableStateOf(false) }
    var customDraft by remember(customInstructions) { mutableStateOf(customInstructions) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .safeDrawingPadding()
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        SettingsTopBar(title = "api key", backLabel = "done", onBack = {
            if (keyDraft.isNotBlank()) onSaveApiKey(keyDraft)
            onSaveCustomInstructions(customDraft)
            onBack()
        })

        Spacer(modifier = Modifier.height(6.dp))

        // API key inline card
        Text(
            text = "google ai (gemini) api key",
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
            Text(
                text = "stored locally with hardware-backed encryption.",
                style = JarvisTypography.statusMono,
                color = palette.secondary
            )
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(palette.background)
                    .border(1.dp, palette.divider, RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 14.dp)
            ) {
                if (keyDraft.isEmpty()) {
                    Text(
                        text = "paste gemini api key",
                        style = JarvisTypography.bodyLight,
                        color = palette.secondary
                    )
                }
                BasicTextField(
                    value = keyDraft,
                    onValueChange = {
                        keyDraft = it.trim()
                        testStatus = null
                    },
                    singleLine = true,
                    visualTransformation = if (revealKey) VisualTransformation.None else PasswordVisualTransformation(),
                    textStyle = JarvisTypography.bodyLight.copy(color = palette.primary),
                    cursorBrush = SolidColor(palette.accent),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                InlineAction("paste") {
                    val clip = clipboard.getText()?.text?.trim()
                    if (!clip.isNullOrEmpty()) {
                        keyDraft = clip
                        testStatus = null
                    }
                }
                InlineAction(if (revealKey) "hide" else "show") {
                    revealKey = !revealKey
                }
                InlineAction("clear", color = palette.secondary) {
                    keyDraft = ""
                    testStatus = null
                    onClearApiKey()
                }
                InlineAction(if (testing) "testing..." else "test") {
                    if (testing || keyDraft.isBlank()) {
                        if (keyDraft.isBlank()) testStatus = "empty"
                        return@InlineAction
                    }
                    testing = true
                    testStatus = null
                    scope.launch {
                        val ok = GeminiLiveClient.testConnection(keyDraft)
                        testStatus = if (ok) "ok" else "failed"
                        testing = false
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HairlineDivider()
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = testStatus?.let { "status: $it" } ?: "tap save to apply",
                    style = JarvisTypography.statusMono,
                    color = palette.secondary
                )
                Text(
                    text = "save key",
                    style = JarvisTypography.statusMono,
                    color = palette.onAccent,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(palette.accent)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            onSaveApiKey(keyDraft)
                            testStatus = if (keyDraft.isNotBlank()) "saved" else "cleared"
                        }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Model selector
        Text(
            text = "gemini live model",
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
                .padding(horizontal = 16.dp)
        ) {
            JarvisConstants.AI_MODELS.forEachIndexed { idx, opt ->
                val selected = aiModel == opt.id
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onSelectModel(opt.id) }
                        .padding(vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = opt.label,
                            style = JarvisTypography.bodyLight,
                            color = if (selected) palette.accent else palette.primary
                        )
                        Text(
                            text = opt.note,
                            style = JarvisTypography.statusMono,
                            color = palette.secondary
                        )
                    }
                    if (selected) {
                        Text(
                            text = "active",
                            style = JarvisTypography.statusMono,
                            color = palette.accent
                        )
                    }
                }
                if (idx != JarvisConstants.AI_MODELS.lastIndex) HairlineDivider()
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Language chips
        Text(
            text = "language",
            style = JarvisTypography.statusMono,
            color = palette.secondary,
            modifier = Modifier.padding(bottom = 10.dp)
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            JarvisConstants.LANGUAGES.forEach { lang ->
                ChoiceChip(
                    label = lang,
                    selected = language.equals(lang, ignoreCase = true),
                    onClick = { onSelectLanguage(lang) }
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Silence timeout
        Text(
            text = "auto-stop after silence",
            style = JarvisTypography.statusMono,
            color = palette.secondary,
            modifier = Modifier.padding(bottom = 10.dp)
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            JarvisConstants.SILENCE_TIMEOUTS_SEC.forEach { sec ->
                ChoiceChip(
                    label = "${sec}s",
                    selected = silenceTimeoutSec == sec,
                    onClick = { onSelectSilenceTimeout(sec) }
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Custom instructions
        Text(
            text = "custom instructions",
            style = JarvisTypography.statusMono,
            color = palette.secondary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(palette.surface)
                .border(1.dp, palette.divider, RoundedCornerShape(10.dp))
                .padding(14.dp)
        ) {
            if (customDraft.isEmpty()) {
                Text(
                    text = "optional extra instructions for how celaeno.ai should respond...",
                    style = JarvisTypography.bodyLight,
                    color = palette.secondary
                )
            }
            BasicTextField(
                value = customDraft,
                onValueChange = {
                    customDraft = it
                    onSaveCustomInstructions(it)
                },
                textStyle = JarvisTypography.bodyLight.copy(color = palette.primary),
                cursorBrush = SolidColor(palette.accent),
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.height(26.dp))
    }
}

@Composable
private fun InlineAction(
    label: String,
    color: androidx.compose.ui.graphics.Color = LocalJarvisPalette.current.accent,
    onClick: () -> Unit
) {
    Text(
        text = label,
        style = JarvisTypography.statusMono,
        color = color,
        modifier = Modifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 4.dp)
    )
}

@Composable
fun ChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalJarvisPalette.current
    Text(
        text = label,
        style = JarvisTypography.statusMono,
        color = if (selected) palette.onAccent else palette.primary,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) palette.accent else palette.surface)
            .border(1.dp, if (selected) palette.accent else palette.divider, RoundedCornerShape(8.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 8.dp)
    )
}
