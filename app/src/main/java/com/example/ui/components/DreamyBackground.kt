package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.ui.theme.BubblegumMid
import com.example.ui.theme.CandyPinkTop
import com.example.ui.theme.DreamyPurpleBottom
import com.example.ui.theme.SoftGlowPink
import com.example.ui.theme.SoftGlowViolet
import com.example.ui.theme.SparkleGold
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private enum class AmbientGlyph { HEART, STAR, DOT }

private data class AmbientParticle(
    val xFraction: Float,
    val startYFraction: Float,
    val speed: Float,
    val swayAmplitude: Float,
    val swayPhase: Float,
    val sizeFraction: Float,
    val alpha: Float,
    val glyph: AmbientGlyph,
    val rotationSpeed: Float,
    val tintGold: Boolean,
)

@Composable
fun DreamyBackground(
    isCelebrating: Boolean,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "dreamy_bg")
    val clock by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ambient_clock",
    )
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ambient_pulse",
    )

    val particles = remember {
        val rng = Random(4207)
        List(30) { index ->
            val glyph = when {
                index % 3 == 0 -> AmbientGlyph.HEART
                index % 3 == 1 -> AmbientGlyph.STAR
                else -> AmbientGlyph.DOT
            }
            AmbientParticle(
                xFraction = rng.nextFloat(),
                startYFraction = rng.nextFloat(),
                speed = when (glyph) {
                    AmbientGlyph.HEART -> 0.5f + rng.nextFloat() * 0.7f
                    AmbientGlyph.STAR -> 0.25f + rng.nextFloat() * 0.45f
                    AmbientGlyph.DOT -> 0.35f + rng.nextFloat() * 0.5f
                },
                swayAmplitude = 0.015f + rng.nextFloat() * 0.03f,
                swayPhase = rng.nextFloat() * (2f * PI).toFloat(),
                sizeFraction = when (glyph) {
                    AmbientGlyph.HEART -> 0.026f + rng.nextFloat() * 0.032f
                    AmbientGlyph.STAR -> 0.02f + rng.nextFloat() * 0.024f
                    AmbientGlyph.DOT -> 0.008f + rng.nextFloat() * 0.01f
                },
                alpha = 0.22f + rng.nextFloat() * 0.38f,
                glyph = glyph,
                rotationSpeed = if (rng.nextBoolean()) 1f else -1f,
                tintGold = glyph == AmbientGlyph.STAR && rng.nextFloat() > 0.45f,
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val shift = sin(pulse) * 0.06f

        // Smooth pink -> bubblegum -> dreamy purple gradient backdrop
        drawRect(
            brush = Brush.linearGradient(
                colors = if (isCelebrating) {
                    listOf(CandyPinkTop, BubblegumMid, DreamyPurpleBottom)
                } else {
                    listOf(CandyPinkTop, BubblegumMid, DreamyPurpleBottom)
                },
                start = Offset(w * (0.1f + shift), 0f),
                end = Offset(w * (0.9f - shift), h),
            )
        )

        // Soft glowing bokeh orbs for depth
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.28f), Color.Transparent),
                center = Offset(w * 0.16f, h * (0.14f + sin(pulse) * 0.02f)),
                radius = w * 0.48f,
            ),
            radius = w * 0.48f,
            center = Offset(w * 0.16f, h * (0.14f + sin(pulse) * 0.02f)),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(SoftGlowPink, Color.Transparent),
                center = Offset(w * 0.88f, h * (0.32f - sin(pulse) * 0.025f)),
                radius = w * 0.5f,
            ),
            radius = w * 0.5f,
            center = Offset(w * 0.88f, h * (0.32f - sin(pulse) * 0.025f)),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(SoftGlowViolet, Color.Transparent),
                center = Offset(w * 0.25f, h * (0.86f + sin(pulse * 0.7f) * 0.02f)),
                radius = w * 0.55f,
            ),
            radius = w * 0.55f,
            center = Offset(w * 0.25f, h * (0.86f + sin(pulse * 0.7f) * 0.02f)),
        )

        // Floating hearts, spinning 4-point sparkles, and twinkling dots
        val minDim = minOf(w, h)
        val speedBoost = if (isCelebrating) 1.55f else 1f
        particles.forEach { p ->
            val progress = (p.startYFraction - clock * p.speed * speedBoost) % 1f
            val yFrac = if (progress < 0f) progress + 1f else progress
            val sway = sin(clock * 2f * PI.toFloat() * 2f + p.swayPhase) * p.swayAmplitude
            val cx = ((p.xFraction + sway) * w).coerceIn(-40f, w + 40f)
            val cy = yFrac * (h + 120f) - 60f
            val particleSize = minDim * p.sizeFraction
            val twinkle = 0.65f + 0.35f * sin(pulse * 2f + p.swayPhase)
            val effectiveAlpha = (p.alpha * twinkle * if (isCelebrating) 1.2f else 1f).coerceIn(0f, 0.9f)

            when (p.glyph) {
                AmbientGlyph.HEART -> {
                    val tilt = sin(pulse + p.swayPhase) * 16f
                    rotate(degrees = tilt, pivot = Offset(cx, cy)) {
                        drawHeart(
                            center = Offset(cx, cy),
                            size = particleSize,
                            color = Color.White.copy(alpha = effectiveAlpha),
                        )
                    }
                }
                AmbientGlyph.STAR -> {
                    val spin = clock * 360f * p.rotationSpeed
                    val starColor = if (p.tintGold) {
                        SparkleGold.copy(alpha = effectiveAlpha)
                    } else {
                        Color.White.copy(alpha = effectiveAlpha)
                    }
                    rotate(degrees = spin, pivot = Offset(cx, cy)) {
                        drawFourPointStar(
                            center = Offset(cx, cy),
                            radius = particleSize * 0.72f,
                            color = starColor,
                        )
                    }
                }
                AmbientGlyph.DOT -> {
                    drawCircle(
                        color = Color.White.copy(alpha = effectiveAlpha),
                        radius = particleSize,
                        center = Offset(cx, cy),
                    )
                }
            }
        }
    }
}

internal fun DrawScope.drawHeart(
    center: Offset,
    size: Float,
    color: Color,
) {
    val half = size * 0.5f
    val path = Path().apply {
        moveTo(center.x, center.y + half * 0.78f)
        cubicTo(
            center.x - half * 1.25f, center.y + half * 0.08f,
            center.x - half * 1.05f, center.y - half * 0.95f,
            center.x, center.y - half * 0.28f,
        )
        cubicTo(
            center.x + half * 1.05f, center.y - half * 0.95f,
            center.x + half * 1.25f, center.y + half * 0.08f,
            center.x, center.y + half * 0.78f,
        )
        close()
    }
    drawPath(path = path, color = color)
}

internal fun DrawScope.drawFourPointStar(
    center: Offset,
    radius: Float,
    color: Color,
) {
    val inner = radius * 0.28f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x + inner * 0.4f, center.y - inner * 0.4f, center.x + radius, center.y)
        quadraticTo(center.x + inner * 0.4f, center.y + inner * 0.4f, center.x, center.y + radius)
        quadraticTo(center.x - inner * 0.4f, center.y + inner * 0.4f, center.x - radius, center.y)
        quadraticTo(center.x - inner * 0.4f, center.y - inner * 0.4f, center.x, center.y - radius)
        close()
    }
    drawPath(path = path, color = color)
}
