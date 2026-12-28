package com.celaeno.ai.ui.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.celaeno.ai.ui.theme.JarvisTypography
import com.celaeno.ai.ui.theme.LocalJarvisPalette

/**
 * Dedicated About page showing celaeno.ai details, links, and the
 * "Made with ❤️ by [GitHub buildsbydipankar]" pill badge.
 */
@Composable
fun AboutScreen(
    onBack: () -> Unit
) {
    val palette = LocalJarvisPalette.current
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .safeDrawingPadding()
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SettingsTopBar(title = "about", backLabel = "back", onBack = onBack)

        Spacer(modifier = Modifier.height(14.dp))

        CelaenoLogo(height = 46.dp)
        Spacer(modifier = Modifier.height(16.dp))
        CelaenoSpectrumBar(modifier = Modifier.fillMaxWidth(0.75f), height = 3.dp)

        Spacer(modifier = Modifier.height(22.dp))

        // App description card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(palette.surface)
                .border(1.dp, palette.divider, RoundedCornerShape(14.dp))
                .padding(18.dp)
        ) {
            Text(
                text = "your voice-first ai assistant",
                style = JarvisTypography.titleLight,
                color = palette.primary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "celaeno.ai brings live Gemini voice conversation, offline wake-word listening, screen sharing, camera vision, customizable bots, and hands-free Android phone control into one minimal app.",
                style = JarvisTypography.bodyLight,
                color = palette.secondary
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // App technical details card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(palette.surface)
                .border(1.dp, palette.divider, RoundedCornerShape(14.dp))
                .padding(horizontal = 18.dp, vertical = 4.dp)
        ) {
            DetailRow("app name", "celaeno.ai")
            HairlineDivider()
            DetailRow("package", "com.celaeno.ai")
            HairlineDivider()
            DetailRow("version", "1.0")
            HairlineDivider()
            DetailRow("creator", "@buildsbydipankar")
            HairlineDivider()
            DetailRow("live engine", "gemini live ws")
            HairlineDivider()
            DetailRow("wake word", "vosk offline")
        }

        Spacer(modifier = Modifier.height(26.dp))

        // Creator links card (Instagram & Website)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(palette.surface)
                .border(1.dp, palette.divider, RoundedCornerShape(14.dp))
                .padding(horizontal = 18.dp, vertical = 4.dp)
        ) {
            LinkRow(
                label = "instagram",
                subtitle = "@buildsbydipankar",
                onClick = { openUrl(context, INSTAGRAM_URL) }
            )
            HairlineDivider()
            LinkRow(
                label = "github",
                subtitle = "github.com/buildsbydipankar",
                onClick = { openUrl(context, GITHUB_URL) }
            )
            HairlineDivider()
            LinkRow(
                label = "portfolio website",
                subtitle = "dipankar.kesug.com",
                onClick = { openUrl(context, WEBSITE_URL) }
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Exact screenshot-style pill badge: "Made with ❤️ by [ (Octocat) buildsbydipankar ]"
        MadeWithGithubBadge(
            username = "buildsbydipankar",
            onClick = { openUrl(context, GITHUB_URL) }
        )

        Spacer(modifier = Modifier.height(28.dp))
    }
}

private const val INSTAGRAM_URL = "https://www.instagram.com/buildsbydipankar/"
private const val GITHUB_URL = "https://github.com/buildsbydipankar"
private const val WEBSITE_URL = "https://dipankar.kesug.com/"

private fun openUrl(context: Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
}

@Composable
private fun MadeWithGithubBadge(
    username: String,
    onClick: () -> Unit
) {
    val outerBrush = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFF1F4E56),
            Color(0xFF143847),
            Color(0xFF174659)
        )
    )
    val innerPillBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF3E444C),
            Color(0xFF21262D)
        )
    )

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(outerBrush)
            .border(1.dp, Color(0x5575B8C8), RoundedCornerShape(50))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(start = 18.dp, end = 8.dp, top = 7.dp, bottom = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Made with ",
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.SansSerif
        )
        Text(
            text = "\u2764",
            color = Color(0xFFFF2433),
            fontSize = 15.sp
        )
        Text(
            text = " by",
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.SansSerif
        )

        Spacer(modifier = Modifier.width(10.dp))

        // Inner dark GitHub pill button
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(innerPillBrush)
                .border(1.dp, Color(0x668B949E), RoundedCornerShape(50))
                .padding(start = 6.dp, end = 14.dp, top = 5.dp, bottom = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                GitHubMark(
                    modifier = Modifier.size(16.dp),
                    color = Color(0xFF21262D)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = username,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.SansSerif,
                letterSpacing = 0.2.sp
            )
        }
    }
}

@Composable
private fun GitHubMark(
    modifier: Modifier = Modifier,
    color: Color = Color(0xFF21262D)
) {
    val pathData = remember {
        "M12,2C6.477,2 2,6.484 2,12.017c0,4.425 2.865,8.18 6.839,9.504 " +
            "0.5,0.092 0.682,-0.217 0.682,-0.483 0,-0.237 -0.008,-0.868 -0.013,-1.703 " +
            "-2.782,0.605 -3.369,-1.343 -3.369,-1.343 -0.454,-1.158 -1.11,-1.466 -1.11,-1.466 " +
            "-0.908,-0.62 0.069,-0.608 0.069,-0.608 1.003,0.07 1.531,1.032 1.531,1.032 " +
            "0.892,1.53 2.341,1.088 2.91,0.832 0.092,-0.647 0.35,-1.088 0.636,-1.338 " +
            "-2.22,-0.253 -4.555,-1.113 -4.555,-4.951 0,-1.093 0.39,-1.988 1.029,-2.688 " +
            "-0.103,-0.253 -0.446,-1.272 0.098,-2.65 0,0 0.84,-0.27 2.75,1.026 " +
            "A9.564,9.564 0 0,1 12,6.844 c0.85,0.004 1.705,0.115 2.504,0.337 " +
            "1.909,-1.296 2.747,-1.027 2.747,-1.027 0.546,1.379 0.202,2.398 0.1,2.651 " +
            "0.64,0.7 1.028,1.595 1.028,2.688 0,3.848 -2.339,4.695 -4.566,4.943 " +
            "0.359,0.309 0.678,0.92 0.678,1.855 0,1.338 -0.012,2.419 -0.012,2.747 " +
            "0,0.268 0.18,0.58 0.688,0.482 A10.019,10.019 0 0,0 22,12.017 " +
            "C22,6.484 17.522,2 12,2Z"
    }
    val parsedPath = remember(pathData) {
        PathParser().parsePathString(pathData).toPath()
    }
    Canvas(modifier = modifier) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        val scaled = Path().apply {
            addPath(parsedPath)
            val m = androidx.compose.ui.graphics.Matrix().apply {
                scale(sx, sy, 1f)
            }
            transform(m)
        }
        drawPath(path = scaled, color = color)
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    val palette = LocalJarvisPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 13.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = JarvisTypography.bodyLight,
            color = palette.secondary
        )
        Text(
            text = value,
            style = JarvisTypography.statusMono,
            color = palette.primary
        )
    }
}

@Composable
private fun LinkRow(
    label: String,
    subtitle: String,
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
            .padding(vertical = 15.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = JarvisTypography.bodyLight,
                color = palette.primary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = JarvisTypography.statusMono,
                color = palette.secondary
            )
        }
        Text(
            text = "open",
            style = JarvisTypography.statusMono,
            color = palette.accent,
            modifier = Modifier.padding(start = 12.dp)
        )
    }
}
