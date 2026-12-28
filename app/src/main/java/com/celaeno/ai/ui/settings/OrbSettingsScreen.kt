package com.celaeno.ai.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.celaeno.ai.data.JarvisConstants
import com.celaeno.ai.ui.orb.JarvisOrb
import com.celaeno.ai.ui.orb.OrbState
import com.celaeno.ai.ui.theme.JarvisTypography
import com.celaeno.ai.ui.theme.LocalJarvisPalette

/**
 * Interactive Orb Studio with a live animated preview and controls for style, size,
 * rotation speed, dot density, and breathing pulse.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OrbSettingsScreen(
    orbStyle: String,
    orbSize: String,
    orbSpeed: String,
    orbDensity: String,
    orbPulse: Boolean,
    onSelectStyle: (String) -> Unit,
    onSelectSize: (String) -> Unit,
    onSelectSpeed: (String) -> Unit,
    onSelectDensity: (String) -> Unit,
    onTogglePulse: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalJarvisPalette.current
    val scrollState = rememberScrollState()

    val previewDp = when (orbSize) {
        "small" -> 140.dp
        "large" -> 210.dp
        else -> 175.dp
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .safeDrawingPadding()
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        SettingsTopBar(title = "orb studio", backLabel = "back", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(palette.surface)
                .border(1.dp, palette.divider, RoundedCornerShape(14.dp)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            JarvisOrb(
                state = OrbState.SPEAKING,
                audioLevel = 0.45f,
                pulseEnabled = orbPulse,
                orbStyle = orbStyle,
                orbSpeed = orbSpeed,
                orbDensity = orbDensity,
                size = previewDp
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(text = "color style", style = JarvisTypography.statusMono, color = palette.secondary)
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            JarvisConstants.ORB_STYLES.forEach { st ->
                ChoiceChip(
                    label = st.replace('_', ' '),
                    selected = orbStyle == st,
                    onClick = { onSelectStyle(st) }
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(text = "size", style = JarvisTypography.statusMono, color = palette.secondary)
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            JarvisConstants.ORB_SIZES.forEach { sz ->
                ChoiceChip(
                    label = sz,
                    selected = orbSize == sz,
                    onClick = { onSelectSize(sz) }
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(text = "rotation speed", style = JarvisTypography.statusMono, color = palette.secondary)
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            JarvisConstants.ORB_SPEEDS.forEach { sp ->
                ChoiceChip(
                    label = sp,
                    selected = orbSpeed == sp,
                    onClick = { onSelectSpeed(sp) }
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(text = "dot density", style = JarvisTypography.statusMono, color = palette.secondary)
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            JarvisConstants.ORB_DENSITIES.forEach { d ->
                ChoiceChip(
                    label = d,
                    selected = orbDensity == d,
                    onClick = { onSelectDensity(d) }
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        HairlineDivider()

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onTogglePulse(!orbPulse) }
                .padding(vertical = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "reactive pulse",
                style = JarvisTypography.bodyLight,
                color = palette.primary
            )
            MonochromeSwitch(checked = orbPulse, onCheckedChange = onTogglePulse)
        }
        HairlineDivider()

        Spacer(modifier = Modifier.height(24.dp))
    }
}
