package com.illusion.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.illusion.app.model.AppSettingsState
import com.illusion.app.model.BgEffectType
import com.illusion.app.model.ParticleStyle

data class IllusionStyleTokens(
    val primary: Color,
    val secondary: Color,
    val background: Color,
    val surface: Color,
    val glassEffect: Boolean,
    val edgeGlow: Boolean,
    val cornerRadius: Dp,
    val uiScale: Float,
    val bgEffect: BgEffectType,
    val particleStyle: ParticleStyle,
    val particleDensity: Float
)

val LocalIllusionTokens = staticCompositionLocalOf {
    IllusionStyleTokens(
        primary = Color(0xFF00D8EB),
        secondary = Color(0xFF007791),
        background = Color(0xFF07090D),
        surface = Color(0xFF0F131A),
        glassEffect = true,
        edgeGlow = true,
        cornerRadius = 18.dp,
        uiScale = 1.0f,
        bgEffect = BgEffectType.RADIAL_GLOW,
        particleStyle = ParticleStyle.FLOATING_ORBS,
        particleDensity = 1.0f
    )
}

@Composable
fun IllusionTheme(
    settings: AppSettingsState,
    content: @Composable () -> Unit
) {
    val primary = Color(settings.primaryColorValue)
    val secondary = Color(settings.secondaryColorValue)
    val bg = Color(settings.backgroundColorValue)
    val surface = Color(settings.surfaceColorValue)
    val scale = settings.uiScale.coerceIn(0.85f, 1.15f)

    val tokens = IllusionStyleTokens(
        primary = primary,
        secondary = secondary,
        background = bg,
        surface = surface,
        glassEffect = settings.glassEffect,
        edgeGlow = settings.edgeGlow,
        cornerRadius = settings.cornerRadius.dp,
        uiScale = scale,
        bgEffect = settings.bgEffect,
        particleStyle = settings.particleStyle,
        particleDensity = settings.particleDensity.coerceIn(0.4f, 1.8f)
    )

    val colorScheme = darkColorScheme(
        primary = primary,
        secondary = secondary,
        background = bg,
        surface = surface,
        onPrimary = Color(0xFF041014),
        onSecondary = Color.White,
        onBackground = Color(0xFFF1F5F9),
        onSurface = Color(0xFFF1F5F9),
        surfaceVariant = surface,
        onSurfaceVariant = Color(0xFF94A3B8)
    )

    val scaledTypography = Typography(
        headlineLarge = TextStyle(fontWeight = FontWeight.Black, fontSize = (32 * scale).sp, letterSpacing = 4.sp),
        headlineMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = (22 * scale).sp),
        titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = (18 * scale).sp),
        titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = (15 * scale).sp),
        bodyLarge = TextStyle(fontWeight = FontWeight.Normal, fontSize = (15 * scale).sp, lineHeight = (22 * scale).sp),
        bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = (13.5f * scale).sp, lineHeight = (20 * scale).sp),
        labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = (13.5f * scale).sp),
        labelMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = (12 * scale).sp)
    )

    CompositionLocalProvider(LocalIllusionTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = scaledTypography,
            content = content
        )
    }
}
