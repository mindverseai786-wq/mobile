package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import com.example.ui.theme.ConfettiLavender
import com.example.ui.theme.ConfettiLemon
import com.example.ui.theme.ConfettiMint
import com.example.ui.theme.ConfettiPeach
import com.example.ui.theme.ConfettiSky
import com.example.ui.theme.HeartCrimson
import com.example.ui.theme.RoseButtonEnd
import com.example.ui.theme.SparkleGold
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private enum class ConfettiShape { RIBBON, CIRCLE, HEART, STAR }

private data class ConfettiPiece(
    val originX: Float,
    val originY: Float,
    val vx: Float,
    val vy: Float,
    val gravity: Float,
    val size: Float,
    val aspect: Float,
    val rotationStart: Float,
    val rotationSpin: Float,
    val flipSpeed: Float,
    val swayFreq: Float,
    val swayAmp: Float,
    val color: Color,
    val shape: ConfettiShape,
    val delay: Float,
)

@Composable
fun ConfettiOverlay(
    burstId: Int,
    modifier: Modifier = Modifier,
) {
    if (burstId <= 0) return

    val progress = remember(burstId) { Animatable(0f) }

    val pieces = remember(burstId) {
        val rng = Random(burstId * 1973 + 91)
        val palette = listOf(
            HeartCrimson,
            RoseButtonEnd,
            SparkleGold,
            ConfettiMint,
            ConfettiSky,
            ConfettiPeach,
            ConfettiLavender,
            ConfettiLemon,
            Color.White,
        )
        List(125) { index ->
            val cannonSide = index % 3
            val originX = when (cannonSide) {
                0 -> 0.14f + rng.nextFloat() * 0.14f
                1 -> 0.72f + rng.nextFloat() * 0.14f
                else -> 0.3f + rng.nextFloat() * 0.4f
            }
            val originY = when (cannonSide) {
                2 -> 0.46f + rng.nextFloat() * 0.1f
                else -> 0.78f + rng.nextFloat() * 0.12f
            }
            val vx = when (cannonSide) {
                0 -> 0.15f + rng.nextFloat() * 0.58f
                1 -> -0.15f - rng.nextFloat() * 0.58f
                else -> (rng.nextFloat() - 0.5f) * 0.85f
            }
            val vy = -(0.62f + rng.nextFloat() * 0.88f)
            val shape = when {
                index % 5 == 0 -> ConfettiShape.HEART
                index % 7 == 0 -> ConfettiShape.STAR
                index % 4 == 0 -> ConfettiShape.CIRCLE
                else -> ConfettiShape.RIBBON
            }
            ConfettiPiece(
                originX = originX,
                originY = originY,
                vx = vx,
                vy = vy,
                gravity = 1.05f + rng.nextFloat() * 0.65f,
                size = when (shape) {
                    ConfettiShape.HEART -> 18f + rng.nextFloat() * 14f
                    ConfettiShape.STAR -> 16f + rng.nextFloat() * 12f
                    ConfettiShape.CIRCLE -> 9f + rng.nextFloat() * 8f
                    ConfettiShape.RIBBON -> 12f + rng.nextFloat() * 10f
                },
                aspect = 0.42f + rng.nextFloat() * 0.3f,
                rotationStart = rng.nextFloat() * 360f,
                rotationSpin = (rng.nextFloat() - 0.5f) * 900f,
                flipSpeed = 4f + rng.nextFloat() * 10f,
                swayFreq = 3f + rng.nextFloat() * 5f,
                swayAmp = 0.01f + rng.nextFloat() * 0.03f,
                color = palette[rng.nextInt(palette.size)],
                shape = shape,
                delay = rng.nextFloat() * 0.14f,
            )
        }
    }

    LaunchedEffect(burstId) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 3200, easing = LinearOutSlowInEasing),
        )
    }

    val tGlobal = progress.value
    if (tGlobal >= 1f) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val densityScale = (minOf(w, h) / 412f).coerceIn(0.8f, 1.8f)

        pieces.forEach { piece ->
            val localT = ((tGlobal - piece.delay) / (1f - piece.delay)).coerceIn(0f, 1f)
            if (localT <= 0f) return@forEach

            val alpha = when {
                localT < 0.72f -> 1f
                else -> (1f - (localT - 0.72f) / 0.28f).coerceIn(0f, 1f)
            }
            val timeSec = localT * 1.9f
            val x = (piece.originX + piece.vx * timeSec + sin(timeSec * piece.swayFreq) * piece.swayAmp) * w
            val y = (piece.originY + piece.vy * timeSec + 0.5f * piece.gravity * timeSec * timeSec) * h
            val rot = piece.rotationStart + piece.rotationSpin * localT
            val flipY = cos(timeSec * piece.flipSpeed).let { if (it in -0.2f..0.2f) 0.2f else it }
            val s = piece.size * densityScale

            if (y > h + 80f || x < -80f || x > w + 80f) return@forEach

            val tinted = piece.color.copy(alpha = alpha)
            rotate(degrees = rot, pivot = Offset(x, y)) {
                when (piece.shape) {
                    ConfettiShape.RIBBON -> {
                        scale(scaleX = 1f, scaleY = flipY, pivot = Offset(x, y)) {
                            drawRoundRect(
                                color = tinted,
                                topLeft = Offset(x - s * 0.5f, y - s * piece.aspect * 0.5f),
                                size = Size(s, s * piece.aspect),
                                cornerRadius = CornerRadius(s * 0.14f, s * 0.14f),
                            )
                        }
                    }
                    ConfettiShape.CIRCLE -> {
                        drawCircle(
                            color = tinted,
                            radius = s * 0.45f,
                            center = Offset(x, y),
                        )
                    }
                    ConfettiShape.HEART -> {
                        drawHeart(
                            center = Offset(x, y),
                            size = s,
                            color = tinted,
                        )
                    }
                    ConfettiShape.STAR -> {
                        drawFourPointStar(
                            center = Offset(x, y),
                            radius = s * 0.55f,
                            color = tinted,
                        )
                    }
                }
            }
        }
    }
}
