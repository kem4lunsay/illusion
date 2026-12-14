package com.illusion.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.illusion.app.model.BgEffectType
import com.illusion.app.model.ParticleStyle
import com.illusion.app.ui.theme.LocalIllusionTokens
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private data class ParticleSeed(
    val xRatio: Float,
    val yRatio: Float,
    val radius: Float,
    val speed: Float,
    val phase: Float,
    val alpha: Float,
    val useSecondary: Boolean
)

@Composable
fun IllusionBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val tokens = LocalIllusionTokens.current

    val infiniteTransition = rememberInfiniteTransition(label = "bg_animations")
    val durationMs = (16000f / tokens.particleSpeed).toInt().coerceIn(6000, 32000)
    val animPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particle_phase"
    )

    val bgBrush = when (tokens.bgEffect) {
        BgEffectType.RADIAL_GLOW -> Brush.radialGradient(
            colors = listOf(
                tokens.primary.copy(alpha = 0.16f),
                tokens.secondary.copy(alpha = 0.06f),
                tokens.background
            ),
            center = Offset(540f, 220f),
            radius = 1250f
        )
        BgEffectType.AMBIENT_MESH -> Brush.verticalGradient(
            colors = listOf(
                tokens.primary.copy(alpha = 0.13f),
                tokens.background,
                tokens.secondary.copy(alpha = 0.11f)
            )
        )
        BgEffectType.AURORA_WAVE -> Brush.linearGradient(
            colors = listOf(
                tokens.primary.copy(alpha = 0.16f),
                tokens.secondary.copy(alpha = 0.12f),
                tokens.background,
                tokens.primary.copy(alpha = 0.08f)
            ),
            start = Offset(0f, 0f),
            end = Offset(1080f, 2200f)
        )
        BgEffectType.CYBER_GRID, BgEffectType.PURE_DARK -> Brush.verticalGradient(
            colors = listOf(tokens.background, tokens.background)
        )
    }

    val particleCount = remember(tokens.particleStyle, tokens.particleDensity) {
        val base = when (tokens.particleStyle) {
            ParticleStyle.NONE -> 0
            ParticleStyle.FLOATING_ORBS -> 22
            ParticleStyle.STARFIELD -> 46
            ParticleStyle.CONSTELLATION -> 26
            ParticleStyle.CYBER_RAIN -> 34
            ParticleStyle.EMBER_RISE -> 32
        }
        (base * tokens.particleDensity).toInt().coerceIn(0, 75)
    }

    val seeds = remember(particleCount) {
        val rnd = Random(20260315)
        List(particleCount) {
            ParticleSeed(
                xRatio = rnd.nextFloat(),
                yRatio = rnd.nextFloat(),
                radius = 1.6f + rnd.nextFloat() * 3.2f,
                speed = 0.45f + rnd.nextFloat() * 0.9f,
                phase = rnd.nextFloat() * (2f * PI.toFloat()),
                alpha = 0.24f + rnd.nextFloat() * 0.55f,
                useSecondary = rnd.nextBoolean()
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.background)
            .background(bgBrush)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Ekstra arka plan efekt katmanları (Aurora veya Siber Izgara)
            if (tokens.bgEffect == BgEffectType.AURORA_WAVE) {
                val waveX = w * 0.5f + sin(animPhase) * (w * 0.28f)
                val waveY = h * 0.22f + cos(animPhase * 0.7f) * 90f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            tokens.primary.copy(alpha = 0.16f),
                            tokens.secondary.copy(alpha = 0.06f),
                            Color.Transparent
                        ),
                        center = Offset(waveX, waveY),
                        radius = w * 0.75f
                    ),
                    radius = w * 0.75f,
                    center = Offset(waveX, waveY)
                )
            } else if (tokens.bgEffect == BgEffectType.CYBER_GRID) {
                val step = 95f
                val gridColor = tokens.primary.copy(alpha = 0.065f)
                var gx = 0f
                while (gx <= w) {
                    drawLine(gridColor, Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
                    gx += step
                }
                var gy = 0f
                while (gy <= h) {
                    drawLine(gridColor, Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
                    gy += step
                }
            }

            // Animasyonlu partiküller
            if (tokens.particleStyle != ParticleStyle.NONE && seeds.isNotEmpty()) {
                val positions = ArrayList<Offset>(seeds.size)

                for (seed in seeds) {
                    val t = animPhase * seed.speed + seed.phase
                    val pos = when (tokens.particleStyle) {
                        ParticleStyle.FLOATING_ORBS -> {
                            val dx = sin(t) * 34f
                            val dy = cos(t * 0.8f) * 42f
                            Offset(
                                x = ((seed.xRatio * w + dx) + w) % w,
                                y = ((seed.yRatio * h + dy) + h) % h
                            )
                        }
                        ParticleStyle.STARFIELD -> {
                            val driftY = (seed.yRatio * h - (animPhase / (2f * PI.toFloat())) * h * seed.speed)
                            val wrappedY = ((driftY % h) + h) % h
                            val twinkleX = seed.xRatio * w + sin(t * 1.5f) * 10f
                            Offset(x = ((twinkleX % w) + w) % w, y = wrappedY)
                        }
                        ParticleStyle.CONSTELLATION -> {
                            val dx = cos(t) * 48f
                            val dy = sin(t * 0.9f) * 48f
                            Offset(
                                x = ((seed.xRatio * w + dx) + w) % w,
                                y = ((seed.yRatio * h + dy) + h) % h
                            )
                        }
                        ParticleStyle.CYBER_RAIN -> {
                            val fallY = (seed.yRatio * h + (animPhase / (2f * PI.toFloat())) * h * (seed.speed * 1.35f)) % h
                            Offset(x = seed.xRatio * w, y = fallY)
                        }
                        ParticleStyle.EMBER_RISE -> {
                            val riseY = ((seed.yRatio * h - (animPhase / (2f * PI.toFloat())) * h * (seed.speed * 1.15f)) % h + h) % h
                            val swayX = ((seed.xRatio * w + sin(t * 1.6f) * 24f) % w + w) % w
                            Offset(x = swayX, y = riseY)
                        }
                        ParticleStyle.NONE -> Offset.Zero
                    }
                    positions.add(pos)

                    val baseColor = if (seed.useSecondary) tokens.secondary else tokens.primary
                    when (tokens.particleStyle) {
                        ParticleStyle.FLOATING_ORBS -> {
                            drawCircle(
                                color = baseColor.copy(alpha = seed.alpha * 0.25f),
                                radius = seed.radius * 3.4f,
                                center = pos
                            )
                            drawCircle(
                                color = baseColor.copy(alpha = seed.alpha),
                                radius = seed.radius * 1.15f,
                                center = pos
                            )
                        }
                        ParticleStyle.STARFIELD -> {
                            val pulse = 0.55f + 0.45f * sin(t * 2.2f)
                            drawCircle(
                                color = Color.White.copy(alpha = seed.alpha * pulse * 0.85f),
                                radius = seed.radius * 0.75f,
                                center = pos
                            )
                        }
                        ParticleStyle.CONSTELLATION -> {
                            drawCircle(
                                color = baseColor.copy(alpha = seed.alpha),
                                radius = seed.radius * 1.1f,
                                center = pos
                            )
                        }
                        ParticleStyle.CYBER_RAIN -> {
                            val streakLen = 14f + seed.radius * 6f
                            drawLine(
                                brush = Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, baseColor.copy(alpha = seed.alpha)),
                                    startY = pos.y - streakLen,
                                    endY = pos.y
                                ),
                                start = Offset(pos.x, pos.y - streakLen),
                                end = pos,
                                strokeWidth = 1.6f
                            )
                        }
                        ParticleStyle.EMBER_RISE -> {
                            drawCircle(
                                color = baseColor.copy(alpha = seed.alpha * 0.32f),
                                radius = seed.radius * 2.6f,
                                center = pos
                            )
                            drawCircle(
                                color = Color.White.copy(alpha = seed.alpha * 0.8f),
                                radius = seed.radius * 0.7f,
                                center = pos
                            )
                        }
                        ParticleStyle.NONE -> Unit
                    }
                }

                if (tokens.particleStyle == ParticleStyle.CONSTELLATION) {
                    val maxDist = 230f
                    for (i in 0 until positions.size) {
                        for (j in i + 1 until positions.size) {
                            val p1 = positions[i]
                            val p2 = positions[j]
                            val dist = hypot(p1.x - p2.x, p1.y - p2.y)
                            if (dist < maxDist) {
                                val lineAlpha = (1f - dist / maxDist) * 0.28f
                                drawLine(
                                    color = tokens.primary.copy(alpha = lineAlpha),
                                    start = p1,
                                    end = p2,
                                    strokeWidth = 1.2f
                                )
                            }
                        }
                    }
                }
            }
        }

        content()
    }
}

@Composable
fun IllusionCard(
    modifier: Modifier = Modifier,
    accentHighlight: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val tokens = LocalIllusionTokens.current
    val shape = RoundedCornerShape(tokens.cornerRadius)

    val containerBg = if (tokens.glassEffect) {
        tokens.surface.copy(alpha = tokens.glassOpacity)
    } else {
        tokens.surface
    }

    val borderBrush = when {
        tokens.edgeGlow && accentHighlight -> Brush.linearGradient(
            colors = listOf(
                tokens.primary.copy(alpha = 0.72f),
                tokens.secondary.copy(alpha = 0.30f),
                tokens.primary.copy(alpha = 0.42f)
            )
        )
        tokens.edgeGlow -> Brush.linearGradient(
            colors = listOf(
                tokens.primary.copy(alpha = 0.34f),
                Color.White.copy(alpha = 0.07f),
                tokens.secondary.copy(alpha = 0.22f)
            )
        )
        else -> Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.09f),
                Color.White.copy(alpha = 0.09f)
            )
        )
    }

    val glowModifier = if (tokens.edgeGlow && accentHighlight) {
        Modifier.shadow(
            elevation = 16.dp,
            shape = shape,
            ambientColor = tokens.primary.copy(alpha = 0.38f),
            spotColor = tokens.primary.copy(alpha = 0.38f)
        )
    } else {
        Modifier
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(glowModifier)
            .clip(shape)
            .background(containerBg)
            .border(width = tokens.borderWidth, brush = borderBrush, shape = shape)
            .padding(18.dp),
        content = content
    )
}
