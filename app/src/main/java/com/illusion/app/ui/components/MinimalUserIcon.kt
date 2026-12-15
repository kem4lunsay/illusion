package com.illusion.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/**
 * Sol üstteki 3 çizgili menü ikonuyla aynı çizgi kalınlığı (2.dp) ve sadelikte
 * çerçevesiz, dolgusuz minimalist kullanıcı çizgi ikonu.
 */
@Composable
fun MinimalLineUserIcon(
    modifier: Modifier = Modifier.size(24.dp),
    tint: Color = Color(0xFFE2E6F3)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokePx = 2.dp.toPx()

        // Baş çemberi (ince çizgisel)
        drawCircle(
            color = tint,
            radius = w * 0.18f,
            center = Offset(w * 0.50f, h * 0.33f),
            style = Stroke(width = strokePx)
        )

        // Omuz yayı (ince çizgisel, yuvarlatılmış uçlu)
        drawArc(
            color = tint,
            startAngle = 195f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(w * 0.16f, h * 0.56f),
            size = Size(w * 0.68f, h * 0.56f),
            style = Stroke(width = strokePx, cap = StrokeCap.Round)
        )
    }
}
