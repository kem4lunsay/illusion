package com.illusion.app.ui.screens
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.animation.core.*

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.illusion.app.model.ReleaseInfo
import com.illusion.app.ui.components.IllusionCard
import com.illusion.app.ui.theme.LocalIllusionTokens

private fun summarizeReleaseNotes(rawBody: String): List<String> {
    val lines = rawBody
        .lines()
        .map { it.trim() }
        .filter { line ->
            line.isNotBlank() &&
                !line.startsWith("#") &&
                !line.startsWith("```") &&
                !line.startsWith("---")
        }
        .map { line ->
            line.removePrefix("-")
                .removePrefix("*")
                .removePrefix("•")
                .replace("**", "")
                .replace("`", "")
                .trim()
        }
        .filter { it.length > 3 }

    if (lines.isNotEmpty()) {
        return lines.take(4).map { item ->
            if (item.length > 120) item.take(117) + "..." else item
        }
    }

    val cleanText = rawBody.replace(Regex("\\s+"), " ").trim()
    return if (cleanText.isBlank()) {
        listOf("Performans ve kararlılık iyileştirmeleri içerir.")
    } else {
        listOf(if (cleanText.length > 160) cleanText.take(157) + "..." else cleanText)
    }
}

@Composable
fun HomeScreen(
    userName: String,
    latestRelease: ReleaseInfo?,
    isCheckingUpdate: Boolean,
    updateAvailable: Boolean,
    isDownloading: Boolean,
    downloadProgress: Float,
    updateStatusMessage: String?,
    onRefreshRelease: () -> Unit,
    onInstallUpdate: () -> Unit
) {
    val tokens = LocalIllusionTokens.current
    val scrollState = rememberScrollState()
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        visible = true
    }

    val heroTransition = rememberInfiniteTransition(label = "hero_illusion_anim")
    val shimmerX by heroTransition.animateFloat(
        initialValue = -180f,
        targetValue = 760f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hero_shimmer"
    )
    val glowPulse by heroTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hero_glow"
    )
    val breatheScale by heroTransition.animateFloat(
        initialValue = 0.985f,
        targetValue = 1.015f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hero_scale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Ortalı, Animasyonlu ILLUSION Başlığı + Çerçevesiz Zarif Hoş Geldin Yazısı
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(650)) + slideInVertically(tween(650)) { -24 }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "ILLUSION",
                    textAlign = TextAlign.Center,
                    modifier = Modifier.graphicsLayer {
                        scaleX = breatheScale
                        scaleY = breatheScale
                    },
                    style = TextStyle(
                        fontFamily = tokens.fontFamily,
                        brush = Brush.linearGradient(
                            colors = listOf(Color.White, tokens.primary, Color.White),
                            start = Offset(shimmerX, 0f),
                            end = Offset(shimmerX + 380f, 80f)
                        ),
                        fontSize = (38 * tokens.uiScale).sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 8.sp,
                        shadow = Shadow(
                            color = tokens.primary.copy(alpha = glowPulse * 0.7f * tokens.logoGlowIntensity),
                            offset = Offset(0f, 0f),
                            blurRadius = 30f * tokens.logoGlowIntensity
                        )
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .width((110 + 36 * glowPulse).dp)
                        .height(2.5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    tokens.primary.copy(alpha = glowPulse),
                                    Color.Transparent
                                )
                            )
                        )
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Çerçevesiz, sade ve modern Hoş geldin + Kullanıcı Adı
                Text(
                    text = "Hoş geldin",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF94A3B8),
                    letterSpacing = 1.5.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(2.dp))
                AnimatedUserName(name = userName)
            }
        }

        // Yeni sürüm bildirimi varsa doğrudan indir & kur kartı
        if (updateAvailable && latestRelease != null) {
            IllusionCard(accentHighlight = true) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NewReleases,
                        contentDescription = null,
                        tint = tokens.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Yeni Sürüm Hazır: ${latestRelease.tagName}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (isDownloading) {
                    LinearProgressIndicator(
                        progress = { downloadProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp),
                        color = tokens.primary,
                        trackColor = Color.White.copy(alpha = 0.12f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "İndiriliyor... %${(downloadProgress * 100).toInt()}",
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.primary
                    )
                } else {
                    Button(
                        onClick = onInstallUpdate,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(tokens.cornerRadius * 0.7f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = tokens.primary,
                            contentColor = Color(0xFF041014)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Güncellemeyi İndir ve Kur",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // Sadece Özet Güncelleme Notlarını Gösteren Temiz Kart
        IllusionCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Güncelleme Notları",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )

                IconButton(
                    onClick = onRefreshRelease,
                    enabled = !isCheckingUpdate,
                    modifier = Modifier.size(32.dp)
                ) {
                    if (isCheckingUpdate) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = tokens.primary
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Yenile",
                            tint = tokens.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
            Spacer(modifier = Modifier.height(12.dp))

            if (latestRelease != null) {
                val summaryItems = remember(latestRelease.body) {
                    summarizeReleaseNotes(latestRelease.body)
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    summaryItems.forEach { bullet ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 7.dp)
                                    .size(6.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(tokens.primary)
                            )
                            Text(
                                text = bullet,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFE2E8F0),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            } else {
                Text(
                    text = updateStatusMessage ?: "Henüz güncelleme notu bulunmuyor.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF94A3B8)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    

            // --- v4.0.0 HIZLI DURUM ŞERİDİ ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF0A0A0F),
                    border = BorderStroke(1.dp, Color(0xFF181822))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Çevrimdışı Kasa",
                            color = Color(0xFFC8CCE0),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "v4.0.0",
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // --- DUYURULAR BÖLÜMÜ ---
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF09090E),
                border = BorderStroke(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                            Color(0xFF1A1A26)
                        )
                    )
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Campaign,
                                contentDescription = "Duyurular",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = "Duyurular",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = "YENİ",
                                color = MaterialTheme.colorScheme.secondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Text(
                        text = "illusion 4.0.0 Büyük Sürümü Yayında!",
                        color = Color(0xFFE6E9F5),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Topluluk kanallarımız (Discord, Instagram ve YouTube) çok yakında Uygulama Hakkında bölümünde aktif edilecek. Geri bildirimleriniz için GitHub depomuzu ziyaret edebilirsiniz.",
                        color = Color(0xFF9499B2),
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                }
            }

            // --- GÜNCELLEME NOTLARI BÖLÜMÜ ---
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF08080C),
                border = BorderStroke(1.dp, Color(0xFF171722))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NewReleases,
                                contentDescription = "Güncelleme Notları",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = "Güncelleme Notları • v4.0.0",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = "4.0.0 sürümüyle birlikte illusion arayüzü daha sade, modern ve akıcı bir yapıya kavuştu:",
                        color = Color(0xFFB4B9CE),
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )

                    val notes = listOf(
                        "Yenilenen Yan Menü: Gereksiz kartlar kaldırıldı, saf siyah zemin ve kompakt 'Menü' başlığıyla daha ferah bir görünüm sağlandı.",
                        "Uygulama Hakkında Merkezi: Ayarlar yanındaki bilgi ikonundan Owner profiline, proje GitHub deposuna ve sosyal medya bağlantılarına tek dokunuşla erişim eklendi.",
                        "Ana Ekran Sadeleştirmesi: Profil simgesindeki mavi çember kaldırıldı; duyurular ve sürüm notları ana ekrana taşındı."
                    )
                    notes.forEach { note ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "•",
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = note,
                                color = Color(0xFF9EA3BA),
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

        }
}


@Composable
fun AnimatedUserName(
    name: String,
    style: TextStyle = MaterialTheme.typography.headlineSmall
) {
    val transition = rememberInfiniteTransition(label = "user_name_shimmer")
    val shift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 600f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmer_shift"
    )
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val brush = Brush.linearGradient(
        colors = listOf(Color.White, primary, secondary, Color.White),
        start = Offset(shift, 0f),
        end = Offset(shift + 260f, 80f)
    )
    Text(
        text = name,
        style = style.copy(
            brush = brush,
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.5).sp
        ),
        maxLines = 1
    )
}
