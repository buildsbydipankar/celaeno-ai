package com.celaeno.ai.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

/**
 * Exact color palette extracted from the celaeno.ai logo:
 * - Light canvas: #F9F9F9
 * - Primary wordmark blue: #2078C4
 * - Rainbow wave spectrum: #92B9E5 -> #4C87CE -> #6A5A9D -> #BF3E63 -> #EB442F -> #F0761B -> #F39F0E -> #FAC306 -> #DDD016 -> #97C334 -> #41B44D -> #069182 -> #0E74AF -> #2264B6
 */
val CelaenoBrandBlue = Color(0xFF2078C4)
val CelaenoBrandBlueDeep = Color(0xFF1C74C0)
val CelaenoSkyBlue = Color(0xFF4BA3E3)

val CelaenoSpectrumColors: List<Color> = listOf(
    Color(0xFF92B9E5),
    Color(0xFF4C87CE),
    Color(0xFF6A5A9D),
    Color(0xFFBF3E63),
    Color(0xFFEB442F),
    Color(0xFFF0761B),
    Color(0xFFF39F0E),
    Color(0xFFFAC306),
    Color(0xFFDDD016),
    Color(0xFF97C334),
    Color(0xFF41B44D),
    Color(0xFF069182),
    Color(0xFF0E74AF),
    Color(0xFF2264B6)
)

@Immutable
data class JarvisPalette(
    val background: Color,
    val surface: Color,
    val primary: Color,
    val accent: Color,
    val secondary: Color,
    val divider: Color,
    val onAccent: Color,
    val spectrum: List<Color>,
    val isDark: Boolean
)

val DarkJarvisPalette = JarvisPalette(
    background = Color(0xFF0B121D),
    surface = Color(0xFF131E2E),
    primary = Color(0xFFEDF4FC),
    accent = CelaenoSkyBlue,
    secondary = Color(0xFF8CA1BA),
    divider = Color(0xFF1F2F45),
    onAccent = Color(0xFF07111C),
    spectrum = CelaenoSpectrumColors,
    isDark = true
)

val LightJarvisPalette = JarvisPalette(
    background = Color(0xFFF9F9F9),
    surface = Color(0xFFFFFFFF),
    primary = Color(0xFF0F2942),
    accent = CelaenoBrandBlue,
    secondary = Color(0xFF5A6E82),
    divider = Color(0xFFDCE4EE),
    onAccent = Color(0xFFFFFFFF),
    spectrum = CelaenoSpectrumColors,
    isDark = false
)

val LocalJarvisPalette = staticCompositionLocalOf { LightJarvisPalette }

object JarvisTypography {
    val bodyLight = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 22.sp
    )

    val titleLight = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 20.sp,
        lineHeight = 26.sp
    )

    val statusMono = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        letterSpacing = 2.0.sp
    )
}

@Composable
fun JarvisTheme(
    isDark: Boolean,
    content: @Composable () -> Unit
) {
    val palette = if (isDark) DarkJarvisPalette else LightJarvisPalette
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as? Activity ?: return@SideEffect
            val window = activity.window
            val bgArgb = palette.background.toArgb()
            window.statusBarColor = bgArgb
            window.navigationBarColor = bgArgb
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !isDark
            controller.isAppearanceLightNavigationBars = !isDark
        }
    }

    val materialColors = if (isDark) {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = palette.onAccent,
            background = palette.background,
            onBackground = palette.primary,
            surface = palette.surface,
            onSurface = palette.primary,
            secondary = palette.secondary,
            outline = palette.divider
        )
    } else {
        lightColorScheme(
            primary = palette.accent,
            onPrimary = palette.onAccent,
            background = palette.background,
            onBackground = palette.primary,
            surface = palette.surface,
            onSurface = palette.primary,
            secondary = palette.secondary,
            outline = palette.divider
        )
    }

    CompositionLocalProvider(LocalJarvisPalette provides palette) {
        MaterialTheme(
            colorScheme = materialColors,
            content = content
        )
    }
}
