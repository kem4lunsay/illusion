package com.illusion.app.ui.components

import android.widget.Toast
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable
fun AboutAppDialog(
    onDismiss: () -> Unit
) {
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary

    val infiniteTransition = rememberInfiniteTransition(label = "owner_glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .wrapContentHeight(),
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFF060609),
            border = BorderStroke(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(primary.copy(alpha = 0.55f), Color(0xFF1A1A24))
                )
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Uygulama Hakkında",
                            color = Color.White,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "illusion • v4.0.1",
                            color = primary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF111118))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Kapat",
                            tint = Color(0xFFA0A4B8),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                HorizontalDivider(color = Color(0xFF15151F))

                // OWNER KARTI (GitHub Profili)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF0D0D14), Color(0xFF13131E))
                            )
                        )
                        .border(
                            width = 1.3.dp,
                            brush = Brush.linearGradient(
                                listOf(primary.copy(alpha = glowAlpha), secondary.copy(alpha = 0.45f))
                            ),
                            shape = RoundedCornerShape(20.dp)
                        )
                        .clickable {
                            uriHandler.openUri("https://github.com/kem4lunsay")
                        }
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(primary.copy(alpha = 0.35f), secondary.copy(alpha = 0.25f))
                                    )
                                )
                                .border(1.5.dp, primary.copy(alpha = 0.85f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "K",
                                color = Color.White,
                                fontSize = 23.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = primary.copy(alpha = 0.18f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Verified,
                                        contentDescription = null,
                                        tint = primary,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = "OWNER",
                                        color = primary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 1.sp
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "kem4lunsay",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "GitHub Profili • @kem4lunsay",
                                color = Color(0xFF8E93A8),
                                fontSize = 12.sp
                            )
                        }

                        Icon(
                            imageVector = Icons.Rounded.OpenInNew,
                            contentDescription = "GitHub Profilini Aç",
                            tint = primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // PROJE GITHUB LİNKİ
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            uriHandler.openUri("https://github.com/kem4lunsay/illusion")
                        },
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF0C0C12),
                    border = BorderStroke(1.dp, Color(0xFF1C1C28))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF151520)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Code,
                                contentDescription = "Proje Deposu",
                                tint = secondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Proje GitHub Deposu",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "github.com/kem4lunsay/illusion",
                                color = Color(0xFF888DA2),
                                fontSize = 11.sp
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.OpenInNew,
                            contentDescription = null,
                            tint = Color(0xFF7A7F96),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // BAĞLANTILAR BÖLÜMÜ (Sadece Discord, Instagram, YouTube Logoları)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Bağlantılar",
                        color = Color(0xFFA5AAC0),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.6.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SocialLogoCard(
                            modifier = Modifier.weight(1f),
                            accentColor = Color(0xFF5865F2),
                            onClick = {
                                Toast.makeText(context, "Discord bağlantısı yakında eklenecek", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            DiscordLogoCanvas(modifier = Modifier.size(24.dp))
                        }

                        SocialLogoCard(
                            modifier = Modifier.weight(1f),
                            accentColor = Color(0xFFE1306C),
                            onClick = {
                                Toast.makeText(context, "Instagram bağlantısı yakında eklenecek", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            InstagramLogoCanvas(modifier = Modifier.size(24.dp))
                        }

                        SocialLogoCard(
                            modifier = Modifier.weight(1f),
                            accentColor = Color(0xFFFF0033),
                            onClick = {
                                Toast.makeText(context, "YouTube bağlantısı yakında eklenecek", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            YouTubeLogoCanvas(modifier = Modifier.size(24.dp))
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF0B0B10),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Çevrimdışı Yerel Depolama",
                            color = Color(0xFF787D94),
                            fontSize = 11.sp
                        )
                        Text(
                            text = "v4.0.1 Stable",
                            color = primary.copy(alpha = 0.85f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SocialLogoCard(
    modifier: Modifier = Modifier,
    accentColor: Color,
    onClick: () -> Unit,
    iconContent: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF0D0D14))
            .border(1.dp, accentColor.copy(alpha = 0.32f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        iconContent()
    }
}

@Composable
private fun DiscordLogoCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.22f, h * 0.25f)
            quadraticBezierTo(w * 0.50f, h * 0.18f, w * 0.78f, h * 0.25f)
            quadraticBezierTo(w * 0.90f, h * 0.50f, w * 0.82f, h * 0.76f)
            quadraticBezierTo(w * 0.66f, h * 0.84f, w * 0.60f, h * 0.76f)
            lineTo(w * 0.56f, h * 0.70f)
            quadraticBezierTo(w * 0.50f, h * 0.72f, w * 0.44f, h * 0.70f)
            lineTo(w * 0.40f, h * 0.76f)
            quadraticBezierTo(w * 0.34f, h * 0.84f, w * 0.18f, h * 0.76f)
            quadraticBezierTo(w * 0.10f, h * 0.50f, w * 0.22f, h * 0.25f)
            close()
        }
        drawPath(path, color = Color(0xFF5865F2))
        drawCircle(Color(0xFF0D0D14), radius = w * 0.085f, center = Offset(w * 0.38f, h * 0.52f))
        drawCircle(Color(0xFF0D0D14), radius = w * 0.085f, center = Offset(w * 0.62f, h * 0.52f))
    }
}

@Composable
private fun InstagramLogoCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val grad = Brush.linearGradient(
            listOf(Color(0xFFF58529), Color(0xFFDD2A7B), Color(0xFF8134AF))
        )
        drawRoundRect(
            brush = grad,
            topLeft = Offset(w * 0.12f, h * 0.12f),
            size = Size(w * 0.76f, h * 0.76f),
            cornerRadius = CornerRadius(w * 0.22f, h * 0.22f),
            style = Stroke(width = w * 0.09f)
        )
        drawCircle(
            brush = grad,
            radius = w * 0.18f,
            center = Offset(w * 0.50f, h * 0.50f),
            style = Stroke(width = w * 0.09f)
        )
        drawCircle(
            color = Color(0xFFDD2A7B),
            radius = w * 0.055f,
            center = Offset(w * 0.71f, h * 0.29f)
        )
    }
}

@Composable
private fun YouTubeLogoCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRoundRect(
            color = Color(0xFFFF0033),
            topLeft = Offset(w * 0.08f, h * 0.20f),
            size = Size(w * 0.84f, h * 0.60f),
            cornerRadius = CornerRadius(w * 0.18f, h * 0.18f)
        )
        val playPath = Path().apply {
            moveTo(w * 0.42f, h * 0.36f)
            lineTo(w * 0.66f, h * 0.50f)
            lineTo(w * 0.42f, h * 0.64f)
            close()
        }
        drawPath(playPath, color = Color.White)
    }
}
