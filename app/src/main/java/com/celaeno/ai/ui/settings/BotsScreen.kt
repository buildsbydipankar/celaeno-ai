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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.celaeno.ai.data.JarvisConstants
import com.celaeno.ai.ui.theme.JarvisTypography
import com.celaeno.ai.ui.theme.LocalJarvisPalette

/**
 * Built-in AI Bots / Personas switcher customizing celaeno.ai's role and expertise.
 */
@Composable
fun BotsScreen(
    selectedBotId: String,
    onSelectBot: (String) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalJarvisPalette.current
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .safeDrawingPadding()
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        SettingsTopBar(title = "bots & personas", backLabel = "back", onBack = onBack)

        Text(
            text = "pick a specialized bot mode for your next voice session.",
            style = JarvisTypography.bodyLight,
            color = palette.secondary,
            modifier = Modifier.padding(bottom = 18.dp)
        )

        JarvisConstants.BOT_PRESETS.forEach { bot ->
            val selected = bot.id == selectedBotId
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.surface)
                    .border(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) palette.accent else palette.divider,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onSelectBot(bot.id) }
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = bot.name,
                        style = JarvisTypography.titleLight,
                        color = if (selected) palette.accent else palette.primary
                    )
                    if (selected) {
                        Text(
                            text = "active",
                            style = JarvisTypography.statusMono,
                            color = palette.accent
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = bot.tagline,
                    style = JarvisTypography.bodyLight,
                    color = palette.secondary
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}
