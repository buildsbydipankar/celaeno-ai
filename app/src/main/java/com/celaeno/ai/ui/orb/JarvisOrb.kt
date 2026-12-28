package com.celaeno.ai.ui.orb

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.celaeno.ai.ui.theme.LocalJarvisPalette
import kotlin.math.PI
import kotlin.math.sin

/**
 * Native Jetpack Compose Canvas 3D Fibonacci dot-sphere orb with customizable style,
 * size, pulse, rotation speed, and dot density.
 */
@Composable
fun JarvisOrb(
    state: OrbState,
    audioLevel: Float,
    pulseEnabled: Boolean = true,
    orbStyle: String = "spectrum",
    orbSpeed: String = "normal",
    orbDensity: String = "balanced",
    size: Dp = 260.dp,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalJarvisPalette.current
    val pointCount = when (orbDensity) {
        "minimal" -> 360
        "dense" -> 1100
        else -> 700
    }
    val sphere = remember(pointCount) { FibonacciSphere(pointCount) }

    val speedMultiplier = when (orbSpeed) {
        "slow" -> 0.55f
        "fast" -> 1.75f
        else -> 1.0f
    }

    val currentState by rememberUpdatedState(state)
    val currentAudio by rememberUpdatedState(audioLevel.coerceIn(0f, 1f))
    val currentPulse by rememberUpdatedState(pulseEnabled)
    val currentSpeedMult by rememberUpdatedState(speedMultiplier)

    var angleY by remember { mutableFloatStateOf(0f) }
    var angleX by remember { mutableFloatStateOf(0.22f) }
    var smoothedAudio by remember { mutableFloatStateOf(0f) }
    var radiusScale by remember { mutableFloatStateOf(1f) }
    var dotScale by remember { mutableFloatStateOf(1f) }
    var orbAlpha by remember { mutableFloatStateOf(0.55f) }
    var spectrumBlend by remember { mutableFloatStateOf(0.18f) }
    var elapsedTime by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos == 0L) {
                    lastNanos = frameNanos
                    return@withFrameNanos
                }
                val dt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = frameNanos
                elapsedTime += dt

                val audioDamp = (1f - kotlin.math.exp(-14f * dt))
                smoothedAudio += (currentAudio - smoothedAudio) * audioDamp

                val activePulse = if (currentPulse) 1f else 0f
                val targetSpeedY: Float
                val targetRadiusScale: Float
                val targetDotScale: Float
                val targetAlpha: Float
                val targetSpectrumBlend: Float

                when (currentState) {
                    OrbState.STANDBY -> {
                        val breath = sin(elapsedTime * 1.6f) * 0.025f * activePulse
                        targetSpeedY = 0.22f
                        targetRadiusScale = 1f + breath
                        targetDotScale = 1f
                        targetAlpha = 0.58f
                        targetSpectrumBlend = 0.16f
                    }
                    OrbState.LISTENING -> {
                        val spread = smoothedAudio * 0.24f * activePulse
                        targetSpeedY = 0.55f + smoothedAudio * 0.35f
                        targetRadiusScale = 1.03f + spread
                        targetDotScale = 1.0f + smoothedAudio * 0.18f * activePulse
                        targetAlpha = 0.94f
                        targetSpectrumBlend = 0.55f
                    }
                    OrbState.THINKING -> {
                        val subtle = sin(elapsedTime * 4.5f) * 0.03f * activePulse
                        targetSpeedY = 1.65f
                        targetRadiusScale = 0.94f + subtle
                        targetDotScale = 0.78f
                        targetAlpha = 0.90f
                        targetSpectrumBlend = 0.85f
                    }
                    OrbState.SPEAKING -> {
                        val pulse = smoothedAudio * 0.34f * activePulse
                        targetSpeedY = 0.75f + smoothedAudio * 0.45f
                        targetRadiusScale = 1.04f + pulse
                        targetDotScale = 1.0f + smoothedAudio * 0.55f * activePulse
                        targetAlpha = 1.0f
                        targetSpectrumBlend = 0.92f
                    }
                }

                val paramDamp = 1f - kotlin.math.exp(-8f * dt)
                radiusScale += (targetRadiusScale - radiusScale) * paramDamp
                dotScale += (targetDotScale - dotScale) * paramDamp
                orbAlpha += (targetAlpha - orbAlpha) * paramDamp
                spectrumBlend += (targetSpectrumBlend - spectrumBlend) * paramDamp

                angleY = (angleY + targetSpeedY * currentSpeedMult * dt) % (2f * PI.toFloat())
                angleX = 0.22f + sin(elapsedTime * 0.4f * currentSpeedMult) * 0.08f
            }
        }
    }

    val tapModifier = if (onClick != null) {
        Modifier.pointerInput(onClick) {
            detectTapGestures(onTap = { onClick() })
        }
    } else {
        Modifier
    }

    val spectrum = palette.spectrum
    val auroraColors = remember {
        listOf(
            Color(0xFF2078C4),
            Color(0xFF069182),
            Color(0xFF41B44D),
            Color(0xFF6A5A9D),
            Color(0xFF4BA3E3)
        )
    }

    Canvas(
        modifier = modifier
            .size(size)
            .then(tapModifier)
    ) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val baseRadius = (this.size.minDimension * 0.33f) * radiusScale
        val densityScale = when (orbDensity) {
            "minimal" -> 1.18f
            "dense" -> 0.85f
            else -> 1.0f
        }
        val baseDotPx = this.size.minDimension * 0.0070f * dotScale * densityScale
        val phaseShift = (elapsedTime * 0.12f * currentSpeedMult) % 1f

        val projected = ArrayList<FibonacciSphere.ProjectedPoint>(sphere.points.size)
        for (p in sphere.points) {
            projected.add(sphere.project(p, angleY, angleX, baseRadius, cx, cy))
        }
        projected.sortBy { it.depth }

        for (pt in projected) {
            val depthNorm = ((pt.depth + 1f) * 0.5f).coerceIn(0f, 1f)
            val radius = baseDotPx * (0.48f + 0.85f * depthNorm) * pt.perspective
            val alpha = ((0.22f + 0.78f * depthNorm) * orbAlpha).coerceIn(0.08f, 1f)

            val dotColor = when (orbStyle) {
                "brand_blue" -> palette.accent
                "monochrome" -> palette.primary
                "aurora" -> {
                    val count = (auroraColors.size - 1).coerceAtLeast(1)
                    val vertNorm = (((pt.screenY - cy) / (baseRadius * 2f)) + 0.5f).coerceIn(0f, 1f)
                    val wavePos = ((vertNorm + phaseShift) % 1f) * count
                    val idx0 = wavePos.toInt().coerceIn(0, count - 1)
                    lerp(auroraColors[idx0], auroraColors[idx0 + 1], wavePos - idx0)
                }
                else -> {
                    val count = (spectrum.size - 1).coerceAtLeast(1)
                    val horizNorm = (((pt.screenX - cx) / (baseRadius * 2f)) + 0.5f).coerceIn(0f, 1f)
                    val wavePos = ((horizNorm + phaseShift) % 1f) * count
                    val idx0 = wavePos.toInt().coerceIn(0, count - 1)
                    val specColor = lerp(spectrum[idx0], spectrum[idx0 + 1], wavePos - idx0)
                    lerp(palette.accent, specColor, spectrumBlend)
                }
            }

            drawCircle(
                color = dotColor.copy(alpha = alpha),
                radius = radius,
                center = Offset(pt.screenX, pt.screenY)
            )
        }
    }
}
