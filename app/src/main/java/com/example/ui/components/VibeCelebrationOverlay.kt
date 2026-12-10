package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.ui.theme.CoralPop
import com.example.ui.theme.MintBright
import com.example.ui.theme.SolarGold
import com.example.ui.theme.VioletBright
import com.example.util.rememberReducedMotion
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiParticle(
    val startXFraction: Float,
    val startYFraction: Float,
    val velocityX: Float,
    val velocityY: Float,
    val sizePx: Float,
    val color: Color,
    val rotationSpeed: Float,
    val isCircle: Boolean
)

@Composable
fun VibeCelebrationOverlay(
    triggerKey: Any,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberReducedMotion()
    if (reducedMotion) return

    val particles = remember(triggerKey) {
        val palette = listOf(VioletBright, MintBright, CoralPop, SolarGold, Color.White)
        val rng = Random(triggerKey.hashCode())
        List(36) {
            val angle = rng.nextFloat() * Math.PI * 2
            val speed = 180f + rng.nextFloat() * 440f
            ConfettiParticle(
                startXFraction = 0.25f + rng.nextFloat() * 0.5f,
                startYFraction = 0.18f + rng.nextFloat() * 0.14f,
                velocityX = (cos(angle) * speed).toFloat(),
                velocityY = (sin(angle) * speed - 220f).toFloat(),
                sizePx = 10f + rng.nextFloat() * 12f,
                color = palette[rng.nextInt(palette.size)],
                rotationSpeed = (rng.nextFloat() - 0.5f) * 360f,
                isCircle = rng.nextBoolean()
            )
        }
    }

    val progress = remember(triggerKey) { Animatable(0f) }

    LaunchedEffect(triggerKey) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1900, easing = LinearEasing)
        )
    }

    if (progress.value < 0.99f) {
        Canvas(modifier = modifier.fillMaxSize()) {
            val t = progress.value
            val alpha = (1f - t * t).coerceIn(0f, 1f)
            val gravity = 920f

            particles.forEach { p ->
                val x = size.width * p.startXFraction + p.velocityX * t
                val y = size.height * p.startYFraction + p.velocityY * t + 0.5f * gravity * t * t
                if (y <= size.height + 40f) {
                    val col = p.color.copy(alpha = alpha)
                    if (p.isCircle) {
                        drawCircle(
                            color = col,
                            radius = p.sizePx * 0.5f,
                            center = Offset(x, y)
                        )
                    } else {
                        rotate(degrees = p.rotationSpeed * t, pivot = Offset(x, y)) {
                            drawRect(
                                color = col,
                                topLeft = Offset(x - p.sizePx / 2f, y - p.sizePx / 2f),
                                size = Size(p.sizePx, p.sizePx * 0.65f)
                            )
                        }
                    }
                }
            }
        }
    }
}
