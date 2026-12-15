package com.illusion.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.illusion.app.ui.theme.IllusionPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AppLaunchSplashOverlay() {
    var visible by rememberSaveable { mutableStateOf(true) }

    val emblemProgress = remember { Animatable(0f) }
    val logoAlpha = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.90f) }
    val lineProgress = remember { Animatable(0f) }
    val badgeAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        if (!visible) return@LaunchedEffect
        launch {
            emblemProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
            )
        }
        delay(90)
        launch {
            logoAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 440, easing = FastOutSlowInEasing)
            )
        }
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.76f, stiffness = 260f)
            )
        }
        delay(140)
        launch {
            lineProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 460, easing = FastOutSlowInEasing)
            )
        }
        delay(140)
        launch {
            badgeAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
            )
        }
        delay(560)
        visible = false
    }

    AnimatedVisibility(
        visible = visible,
        exit = fadeOut(animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing)) +
            scaleOut(
                targetScale = 1.03f,
                animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing)
            )
    ) {
        val primary = MaterialTheme.colorScheme.primary
        val secondary = MaterialTheme.colorScheme.secondary
        val ep = emblemProgress.value

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            primary.copy(alpha = 0.16f),
                            IllusionPalette.DeepObsidian,
                            IllusionPalette.PitchBlack
                        ),
                        radius = 960f
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Geometrik Prizma Amblem
                Canvas(
                    modifier = Modifier
                        .size(56.dp)
                        .graphicsLayer {
                            alpha = ep
                            scaleX = 0.82f + 0.18f * ep
                            scaleY = 0.82f + 0.18f * ep
                        }
                ) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val r = size.minDimension * 0.42f

                    val outerDiamond = Path().apply {
                        moveTo(cx, cy - r)
                        lineTo(cx + r, cy)
                        lineTo(cx, cy + r)
                        lineTo(cx - r, cy)
                        close()
                    }
                    drawPath(
                        path = outerDiamond,
                        brush = Brush.linearGradient(
                            listOf(primary, IllusionPalette.PlatinumBright, secondary)
                        ),
                        style = Stroke(
                            width = 2.4.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )

                    val innerR = r * 0.45f * ep
                    val innerDiamond = Path().apply {
                        moveTo(cx, cy - innerR)
                        lineTo(cx + innerR, cy)
                        lineTo(cx, cy + innerR)
                        lineTo(cx - innerR, cy)
                        close()
                    }
                    drawPath(
                        path = innerDiamond,
                        color = primary.copy(alpha = 0.25f * ep)
                    )
                }

                Text(
                    text = "ILLUSION",
                    color = IllusionPalette.PlatinumBright,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (5.5f + 4.5f * logoAlpha.value).sp,
                    modifier = Modifier.graphicsLayer {
                        alpha = logoAlpha.value
                        scaleX = logoScale.value
                        scaleY = logoScale.value
                    }
                )

                Box(
                    modifier = Modifier
                        .width((132f * lineProgress.value).dp)
                        .height(2.5.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color.Transparent,
                                    primary,
                                    IllusionPalette.PlatinumBright,
                                    secondary,
                                    Color.Transparent
                                )
                            )
                        )
                )

                Box(
                    modifier = Modifier
                        .graphicsLayer { alpha = badgeAlpha.value }
                        .clip(RoundedCornerShape(50))
                        .background(IllusionPalette.CardElevated.copy(alpha = 0.88f))
                        .border(
                            width = 0.8.dp,
                            color = primary.copy(alpha = 0.38f),
                            shape = RoundedCornerShape(50)
                        )
                        .padding(horizontal = 13.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "v4.0.4",
                        color = IllusionPalette.PlatinumMid,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}
