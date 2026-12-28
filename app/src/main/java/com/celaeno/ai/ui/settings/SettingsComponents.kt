package com.celaeno.ai.ui.settings

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.celaeno.ai.R
import com.celaeno.ai.ui.theme.JarvisTypography
import com.celaeno.ai.ui.theme.LocalJarvisPalette

/**
 * Nova / MAX-inspired blueprint grid + top radial spotlight backdrop adapted
 * to both celaeno.ai Light and Dark palettes.
 */
@Composable
fun CelaenoGridBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalJarvisPalette.current
    val gridColor = if (palette.isDark) {
        Color.White.copy(alpha = 0.035f)
    } else {
        palette.accent.copy(alpha = 0.045f)
    }
    val spotlightColor = if (palette.isDark) {
        palette.accent.copy(alpha = 0.16f)
    } else {
        palette.accent.copy(alpha = 0.08f)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(spotlightColor, Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.08f),
                    radius = size.maxDimension * 0.65f
                )
            )
            val step = 34.dp.toPx()
            var x = 0f
            while (x <= size.width) {
                drawLine(
                    color = gridColor,
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1f
                )
                x += step
            }
            var y = 0f
            while (y <= size.height) {
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f
                )
                y += step
            }
        }
        content()
    }
}

@Composable
fun CelaenoStatusBadge(
    label: String,
    dotColor: Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalJarvisPalette.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(palette.surface.copy(alpha = if (palette.isDark) 0.85f else 0.94f))
            .border(1.dp, palette.divider, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = JarvisTypography.statusMono.copy(fontSize = 10.sp, letterSpacing = 1.2.sp),
            color = palette.primary
        )
    }
}

@Composable
fun CelaenoLogo(
    modifier: Modifier = Modifier,
    height: Dp = 28.dp
) {
    val palette = LocalJarvisPalette.current
    val logoRes = if (palette.isDark) R.drawable.celaeno_logo_dark else R.drawable.celaeno_logo_light
    Image(
        painter = painterResource(id = logoRes),
        contentDescription = "celaeno.ai",
        contentScale = ContentScale.FillHeight,
        modifier = modifier.height(height)
    )
}

@Composable
fun CelaenoSpectrumBar(
    modifier: Modifier = Modifier,
    height: Dp = 3.dp
) {
    val palette = LocalJarvisPalette.current
    Box(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(Brush.horizontalGradient(palette.spectrum))
    )
}

@Composable
fun HairlineDivider(modifier: Modifier = Modifier) {
    val palette = LocalJarvisPalette.current
    val onePx = with(LocalDensity.current) { 1.toDp() }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(onePx)
            .background(palette.divider)
    )
}

@Composable
fun SettingsTopBar(
    title: String,
    backLabel: String = "back",
    onBack: () -> Unit
) {
    val palette = LocalJarvisPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = JarvisTypography.statusMono,
            color = palette.accent
        )
        Text(
            text = backLabel,
            style = JarvisTypography.statusMono,
            color = palette.secondary,
            modifier = Modifier
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onBack
                )
                .padding(4.dp)
        )
    }
}

@Composable
fun MonochromeSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalJarvisPalette.current
    val onePx = with(LocalDensity.current) { 1.toDp() }
    Box(
        modifier = Modifier
            .width(48.dp)
            .height(26.dp)
            .clip(RoundedCornerShape(50))
            .border(onePx, if (checked) palette.accent else palette.divider, RoundedCornerShape(50))
            .background(if (checked) palette.accent else palette.surface)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onCheckedChange(!checked) }
            .padding(3.dp)
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .align(if (checked) Alignment.CenterEnd else Alignment.CenterStart)
                .clip(CircleShape)
                .background(if (checked) palette.onAccent else palette.secondary)
        )
    }
}
