package com.illusion.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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

    val logoAlpha = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.88f) }
    val lineProgress = remember { Animatable(0f) }
    val badgeAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        if (!visible) return@LaunchedEffect
        launch {
            logoAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
            )
        }
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.74f,
                    stiffness = 280f
                )
            )
        }
        delay(120)
        launch {
            lineProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
            )
        }
        delay(140)
        launch {
            badgeAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
            )
        }
        delay(520)
        visible = false
    }

    AnimatedVisibility(
        visible = visible,
        exit = fadeOut(animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)) +
            scaleOut(
                targetScale = 1.04f,
                animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
            )
    ) {
        val primary = MaterialTheme.colorScheme.primary
        val secondary = MaterialTheme.colorScheme.secondary

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            primary.copy(alpha = 0.15f),
                            IllusionPalette.DeepObsidian,
                            IllusionPalette.PitchBlack
                        ),
                        radius = 950f
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "ILLUSION",
                    color = IllusionPalette.PlatinumBright,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (6f + 4f * logoAlpha.value).sp,
                    modifier = Modifier.graphicsLayer {
                        alpha = logoAlpha.value
                        scaleX = logoScale.value
                        scaleY = logoScale.value
                    }
                )

                Box(
                    modifier = Modifier
                        .width((124f * lineProgress.value).dp)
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
                        .background(IllusionPalette.CardElevated.copy(alpha = 0.85f))
                        .border(
                            width = 0.8.dp,
                            color = primary.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(50)
                        )
                        .padding(horizontal = 12.dp, vertical = 4.dp)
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
