package com.illusion.app.ui.components

import android.graphics.BitmapFactory
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Composable
fun AboutAppDialog(
    onDismiss: () -> Unit
) {
    val uriHandler = LocalUriHandler.current
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary

    // Platin & parlak gümüş renk paleti
    val platinumBright = Color(0xFFF8FAFC)
    val platinumLight = Color(0xFFE5E4E2)
    val platinumMid = Color(0xFFCBD5E1)
    val platinumSilver = Color(0xFF94A3B8)

    // GitHub profil fotoğrafını çek (kem4lunsay)
    var avatarBitmap by remember { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(Unit) {
        avatarBitmap = withContext(Dispatchers.IO) {
            try {
                val connection = URL("https://avatars.githubusercontent.com/kem4lunsay?s=240").openConnection().apply {
                    connectTimeout = 5000
                    readTimeout = 5000
                    setRequestProperty("User-Agent", "illusion-android-app")
                }
                connection.getInputStream().use { stream ->
                    BitmapFactory.decodeStream(stream)?.asImageBitmap()
                }
            } catch (_: Exception) {
                null
            }
        }
    }

    // Sosyal medya ikonları için temaya uyumlu şık bildirim durumu
    var bannerMessage by remember { mutableStateOf<String?>(null) }
    var bannerAccent by remember { mutableStateOf(platinumLight) }
    LaunchedEffect(bannerMessage) {
        if (bannerMessage != null) {
            delay(2400)
            bannerMessage = null
        }
    }

    // Platin çerçeve hafif parıltı animasyonu
    val infiniteTransition = rememberInfiniteTransition(label = "platinum_shimmer")
    val shimmerOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 700f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmer_offset"
    )
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )

    val platinumBorderBrush = Brush.linearGradient(
        colors = listOf(
            platinumSilver.copy(alpha = 0.55f),
            platinumBright.copy(alpha = glowPulse),
            platinumLight.copy(alpha = 0.85f),
            platinumSilver.copy(alpha = 0.50f),
            platinumBright.copy(alpha = glowPulse * 0.9f)
        ),
        start = Offset(shimmerOffset * 0.4f, 0f),
        end = Offset(shimmerOffset + 320f, 220f)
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
                    listOf(platinumLight.copy(alpha = 0.35f), Color(0xFF1A1A24))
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
                            text = "illusion • v4.0.2",
                            color = platinumMid,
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

                // PLATİN OWNER KARTI (GitHub Profili + Canlı GitHub Profil Fotoğrafı)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFF0E0F14),
                                    Color(0xFF171923),
                                    Color(0xFF0D0E13)
                                )
                            )
                        )
                        .border(
                            width = 1.6.dp,
                            brush = platinumBorderBrush,
                            shape = RoundedCornerShape(22.dp)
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
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF232632), Color(0xFF14161E))
                                    )
                                )
                                .border(1.8.dp, platinumBorderBrush, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            val bmp = avatarBitmap
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp,
                                    contentDescription = "kem4lunsay GitHub Profil Resmi",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Text(
                                    text = "K",
                                    color = platinumBright,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                platinumLight.copy(alpha = 0.24f),
                                                platinumSilver.copy(alpha = 0.12f)
                                            )
                                        )
                                    )
                                    .border(
                                        width = 0.9.dp,
                                        brush = Brush.horizontalGradient(
                                            listOf(
                                                platinumBright.copy(alpha = 0.80f),
                                                platinumSilver.copy(alpha = 0.40f)
                                            )
                                        ),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 9.dp, vertical = 3.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Verified,
                                        contentDescription = null,
                                        tint = platinumBright,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "OWNER",
                                        color = platinumBright,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 1.3.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "kem4lunsay",
                                color = platinumBright,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "GitHub Profili • @kem4lunsay",
                                color = platinumSilver,
                                fontSize = 12.sp
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(platinumLight.copy(alpha = 0.08f))
                                .border(0.8.dp, platinumLight.copy(alpha = 0.25f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.OpenInNew,
                                contentDescription = "GitHub Profilini Aç",
                                tint = platinumBright,
                                modifier = Modifier.size(16.dp)
                            )
                        }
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

                // BAĞLANTILAR BÖLÜMÜ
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
                                bannerAccent = Color(0xFF5865F2)
                                bannerMessage = "Discord topluluk bağlantısı yakında aktif edilecek"
                            }
                        ) {
                            DiscordLogoCanvas(modifier = Modifier.size(24.dp))
                        }

                        SocialLogoCard(
                            modifier = Modifier.weight(1f),
                            accentColor = Color(0xFFE1306C),
                            onClick = {
                                bannerAccent = Color(0xFFE1306C)
                                bannerMessage = "Instagram hesabı yakında aktif edilecek"
                            }
                        ) {
                            InstagramLogoCanvas(modifier = Modifier.size(24.dp))
                        }

                        SocialLogoCard(
                            modifier = Modifier.weight(1f),
                            accentColor = Color(0xFFFF0033),
                            onClick = {
                                bannerAccent = Color(0xFFFF0033)
                                bannerMessage = "YouTube kanalı yakında aktif edilecek"
                            }
                        ) {
                            YouTubeLogoCanvas(modifier = Modifier.size(24.dp))
                        }
                    }

                    AnimatedVisibility(
                        visible = bannerMessage != null,
                        enter = fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 2 },
                        exit = fadeOut(tween(200)) + slideOutVertically(tween(200)) { it / 2 }
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF101118),
                            border = BorderStroke(1.dp, bannerAccent.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(bannerAccent)
                                )
                                Text(
                                    text = bannerMessage.orEmpty(),
                                    color = platinumLight,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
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
                            text = "v4.0.2 Stable",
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
