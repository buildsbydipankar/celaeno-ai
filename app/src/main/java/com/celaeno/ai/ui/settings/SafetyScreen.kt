package com.celaeno.ai.ui.settings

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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import com.celaeno.ai.ui.theme.JarvisTypography
import com.celaeno.ai.ui.theme.LocalJarvisPalette

/**
 * MAX-inspired Safety & SOS screen:
 * - Anti-Theft Motion & Charger-Unplug Siren Guard
 * - Locally stored Emergency SOS contact + one-tap SOS dialer
 */
@Composable
fun SafetyScreen(
    isGuardArmed: Boolean,
    isAlarming: Boolean,
    guardStatusText: String,
    sosName: String,
    sosNumber: String,
    onToggleGuard: () -> Unit,
    onSaveSos: (String, String) -> Unit,
    onTriggerSos: () -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalJarvisPalette.current
    val scrollState = rememberScrollState()

    var nameDraft by remember(sosName) { mutableStateOf(sosName) }
    var numberDraft by remember(sosNumber) { mutableStateOf(sosNumber) }

    val dangerColor = Color(0xFFEB442F)
    val safeEmerald = Color(0xFF10B981)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .safeDrawingPadding()
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        SettingsTopBar(title = "safety & sos", backLabel = "back", onBack = {
            onSaveSos(nameDraft, numberDraft)
            onBack()
        })

        Spacer(modifier = Modifier.height(8.dp))

        // Anti-Theft Siren Guard card
        Text(
            text = "anti-theft siren guard",
            style = JarvisTypography.statusMono,
            color = palette.secondary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(palette.surface)
                .border(
                    1.dp,
                    when {
                        isAlarming -> dangerColor
                        isGuardArmed -> safeEmerald
                        else -> palette.divider
                    },
                    RoundedCornerShape(14.dp)
                )
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isAlarming) "alarm triggered" else if (isGuardArmed) "guard armed" else "guard off",
                        style = JarvisTypography.titleLight,
                        color = if (isAlarming) dangerColor else if (isGuardArmed) safeEmerald else palette.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = guardStatusText,
                        style = JarvisTypography.statusMono,
                        color = palette.secondary
                    )
                }
                MonochromeSwitch(
                    checked = isGuardArmed,
                    onCheckedChange = { onToggleGuard() }
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "triggers a loud alarm if anyone moves your phone or unplugs it from charging (3s grace period after arming).",
                style = JarvisTypography.bodyLight,
                color = palette.secondary
            )
            if (isAlarming) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "stop alarm",
                    style = JarvisTypography.statusMono,
                    color = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(dangerColor)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onToggleGuard
                        )
                        .padding(vertical = 12.dp)
                        .padding(horizontal = 16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Local Emergency SOS Contact
        Text(
            text = "emergency sos contact (local only)",
            style = JarvisTypography.statusMono,
            color = palette.secondary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(palette.surface)
                .border(1.dp, palette.divider, RoundedCornerShape(14.dp))
                .padding(18.dp)
        ) {
            Text(
                text = "contact name",
                style = JarvisTypography.statusMono,
                color = palette.secondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(palette.background)
                    .border(1.dp, palette.divider, RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 12.dp)
            ) {
                if (nameDraft.isEmpty()) {
                    Text(
                        text = "e.g. Mom, Home, Emergency",
                        style = JarvisTypography.bodyLight,
                        color = palette.secondary
                    )
                }
                BasicTextField(
                    value = nameDraft,
                    onValueChange = {
                        nameDraft = it
                        onSaveSos(it, numberDraft)
                    },
                    singleLine = true,
                    textStyle = JarvisTypography.bodyLight.copy(color = palette.primary),
                    cursorBrush = SolidColor(palette.accent),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "phone number (defaults to 112)",
                style = JarvisTypography.statusMono,
                color = palette.secondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(palette.background)
                    .border(1.dp, palette.divider, RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 12.dp)
            ) {
                if (numberDraft.isEmpty()) {
                    Text(
                        text = "+91 ... or 112",
                        style = JarvisTypography.bodyLight,
                        color = palette.secondary
                    )
                }
                BasicTextField(
                    value = numberDraft,
                    onValueChange = {
                        numberDraft = it
                        onSaveSos(nameDraft, it)
                    },
                    singleLine = true,
                    textStyle = JarvisTypography.bodyLight.copy(color = palette.primary),
                    cursorBrush = SolidColor(palette.accent),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(dangerColor.copy(alpha = 0.14f))
                    .border(1.dp, dangerColor.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            onSaveSos(nameDraft, numberDraft)
                            onTriggerSos()
                        }
                    )
                    .padding(vertical = 13.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "open sos dialer (${nameDraft.ifBlank { numberDraft.ifBlank { "112" } }})",
                    style = JarvisTypography.statusMono,
                    color = dangerColor
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
