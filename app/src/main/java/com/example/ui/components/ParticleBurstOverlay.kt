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
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class ParticleSpec(
    val angleRad: Float,
    val speed: Float,
    val radius: Float,
    val color: Color
)

@Composable
fun ParticleBurstOverlay(
    burstTrigger: Int,
    modifier: Modifier = Modifier
) {
    if (burstTrigger <= 0) return

    val progress = remember(burstTrigger) { Animatable(0f) }
    val particles = remember(burstTrigger) {
        val rng = Random(burstTrigger * 7919)
        val palette = listOf(NeonCyan, NeonPurple, NeonAmber)
        List(28) { idx ->
            ParticleSpec(
                angleRad = (idx.toFloat() / 28f) * (2f * PI.toFloat()) + rng.nextFloat() * 0.25f,
                speed = 160f + rng.nextFloat() * 260f,
                radius = 4f + rng.nextFloat() * 5f,
                color = palette[idx % palette.size]
            )
        }
    }

    LaunchedEffect(burstTrigger) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 750, easing = LinearEasing)
        )
    }

    val p = progress.value
    if (p < 1f) {
        Canvas(modifier = modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height * 0.36f
            val alpha = (1f - p).coerceIn(0f, 1f)
            particles.forEach { pt ->
                val dist = pt.speed * p * (1.2f - 0.3f * p)
                val x = cx + cos(pt.angleRad) * dist
                val y = cy + sin(pt.angleRad) * dist + (p * p * 90f)
                drawCircle(
                    color = pt.color.copy(alpha = alpha),
                    radius = pt.radius * (1f - 0.35f * p),
                    center = Offset(x, y)
                )
            }
        }
    }
}
