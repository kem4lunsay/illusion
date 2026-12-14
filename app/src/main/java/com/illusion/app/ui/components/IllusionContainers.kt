package com.illusion.app.ui.components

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.illusion.app.model.BgEffectType
import com.illusion.app.ui.theme.LocalIllusionTokens

@Composable
fun IllusionBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val tokens = LocalIllusionTokens.current
    val bgBrush = when (tokens.bgEffect) {
        BgEffectType.RADIAL_GLOW -> Brush.radialGradient(
            colors = listOf(
                tokens.primary.copy(alpha = 0.14f),
                tokens.secondary.copy(alpha = 0.05f),
                tokens.background
            ),
            center = Offset(500f, 180f),
            radius = 1200f
        )
        BgEffectType.AMBIENT_MESH -> Brush.verticalGradient(
            colors = listOf(
                tokens.primary.copy(alpha = 0.10f),
                tokens.background,
                tokens.secondary.copy(alpha = 0.08f)
            )
        )
        BgEffectType.PURE_DARK -> Brush.verticalGradient(
            colors = listOf(tokens.background, tokens.background)
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.background)
            .background(bgBrush)
    ) {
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
        tokens.surface.copy(alpha = 0.72f)
    } else {
        tokens.surface
    }

    val borderBrush = when {
        tokens.edgeGlow && accentHighlight -> Brush.linearGradient(
            colors = listOf(
                tokens.primary.copy(alpha = 0.65f),
                tokens.secondary.copy(alpha = 0.25f),
                tokens.primary.copy(alpha = 0.35f)
            )
        )
        tokens.edgeGlow -> Brush.linearGradient(
            colors = listOf(
                tokens.primary.copy(alpha = 0.32f),
                Color.White.copy(alpha = 0.06f),
                tokens.secondary.copy(alpha = 0.20f)
            )
        )
        else -> Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.08f),
                Color.White.copy(alpha = 0.08f)
            )
        )
    }

    val glowModifier = if (tokens.edgeGlow && accentHighlight) {
        Modifier.shadow(
            elevation = 14.dp,
            shape = shape,
            ambientColor = tokens.primary.copy(alpha = 0.35f),
            spotColor = tokens.primary.copy(alpha = 0.35f)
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
            .border(width = 1.dp, brush = borderBrush, shape = shape)
            .padding(18.dp),
        content = content
    )
}
