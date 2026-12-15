package com.illusion.app.ui.screens
import androidx.compose.material.icons.rounded.Tune
import com.illusion.app.ui.theme.IllusionPalette
import com.illusion.app.ui.components.CollapsibleSettingsCard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.illusion.app.BuildConfig
import com.illusion.app.model.AppSettingsState
import com.illusion.app.model.BgEffectType
import com.illusion.app.model.BorderThicknessPreset
import com.illusion.app.model.BuiltInPresets
import com.illusion.app.model.FontStylePreset
import com.illusion.app.model.ParticleStyle
import com.illusion.app.model.ReleaseInfo
import com.illusion.app.ui.components.IllusionCard
import com.illusion.app.ui.theme.LocalIllusionTokens
import kotlin.math.roundToInt

private val CustomColorSwatches = listOf(
    0xFF00D8EB, 0xFF3B82F6, 0xFF6366F1, 0xFFA855F7,
    0xFFEC4899, 0xFFF43F5E, 0xFFF59E0B, 0xFF10B981,
    0xFF14B8A6, 0xFFE2E8F0
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: AppSettingsState,
    onUpdateSettings: (AppSettingsState) -> Unit,
    onResetVisualDefaults: () -> Unit,
    latestRelease: ReleaseInfo?,
    isCheckingUpdate: Boolean,
    updateAvailable: Boolean,
    isDownloading: Boolean,
    downloadProgress: Float,
    updateStatusMessage: String?,
    onManualCheckUpdate: () -> Unit,
    onInstallUpdate: () -> Unit
) {
    val tokens = LocalIllusionTokens.current

    var primaryHexText by remember(settings.customPrimaryHex) {
        mutableStateOf(String.format("%06X", 0xFFFFFF and settings.customPrimaryHex.toInt()))
    }
    var secondaryHexText by remember(settings.customSecondaryHex) {
        mutableStateOf(String.format("%06X", 0xFFFFFF and settings.customSecondaryHex.toInt()))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text(
            text = "Ayarlar",
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White
        )

        // ============================================================
        // KATEGORİ 1: KİŞİSELLEŞTİRME VE UYGULAMA TEMASI
        // ============================================================
        IllusionCard(accentHighlight = true) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Palette,
                    contentDescription = null,
                    tint = tokens.primary
                )
                Text(
                    text = "Kişiselleştirme ve Uygulama Teması",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Hazır Renk Paletleri (8 Tema)",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFFCBD5E1)
            )
            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                BuiltInPresets.chunked(2).forEach { rowPresets ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowPresets.forEach { preset ->
                            val isSelected = !settings.useCustomColors && settings.presetId == preset.id
                            val pColor = Color(preset.primaryHex)
                            val bgPreview = Color(preset.bgHex)

                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(tokens.cornerRadius * 0.7f))
                                    .background(bgPreview)
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) pColor else Color.White.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(tokens.cornerRadius * 0.7f)
                                    )
                                    .clickable {
                                        onUpdateSettings(
                                            settings.copy(
                                                presetId = preset.id,
                                                useCustomColors = false
                                            )
                                        )
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(pColor)
                                )
                                Text(
                                    text = preset.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    maxLines = 1,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = pColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
            Spacer(modifier = Modifier.height(14.dp))

            SettingSwitchRow(
                title = "Özel Renk Paleti Kullan",
                subtitle = "Ana ve ikincil vurgu renklerini manuel belirle",
                checked = settings.useCustomColors,
                onCheckedChange = { onUpdateSettings(settings.copy(useCustomColors = it)) }
            )

            if (settings.useCustomColors) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Ana Renk Seçimi",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF94A3B8)
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CustomColorSwatches.forEach { hex ->
                        ColorDot(
                            color = Color(hex),
                            selected = settings.customPrimaryHex == hex,
                            onClick = { onUpdateSettings(settings.copy(customPrimaryHex = hex)) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = primaryHexText,
                    onValueChange = { raw ->
                        val cleaned = raw.filter { it.isDigit() || it.lowercaseChar() in 'a'..'f' }.take(6).uppercase()
                        primaryHexText = cleaned
                        if (cleaned.length == 6) {
                            cleaned.toLongOrNull(16)?.let { rgb ->
                                onUpdateSettings(settings.copy(customPrimaryHex = 0xFF000000L or rgb))
                            }
                        }
                    },
                    label = { Text("Ana Renk HEX (#RRGGBB)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = tokens.primary,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.16f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "İkincil Renk Seçimi",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF94A3B8)
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CustomColorSwatches.forEach { hex ->
                        ColorDot(
                            color = Color(hex),
                            selected = settings.customSecondaryHex == hex,
                            onClick = { onUpdateSettings(settings.copy(customSecondaryHex = hex)) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = secondaryHexText,
                    onValueChange = { raw ->
                        val cleaned = raw.filter { it.isDigit() || it.lowercaseChar() in 'a'..'f' }.take(6).uppercase()
                        secondaryHexText = cleaned
                        if (cleaned.length == 6) {
                            cleaned.toLongOrNull(16)?.let { rgb ->
                                onUpdateSettings(settings.copy(customSecondaryHex = 0xFF000000L or rgb))
                            }
                        }
                    },
                    label = { Text("İkincil Renk HEX (#RRGGBB)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = tokens.primary,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.16f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
            Spacer(modifier = Modifier.height(12.dp))

            // Cam Efekti ve Saydamlık
            SettingSwitchRow(
                title = "Cam Efekti (Glassmorphism)",
                subtitle = "Kart yüzeylerinde yarı saydam derinlik katmanı",
                checked = settings.glassEffect,
                onCheckedChange = { onUpdateSettings(settings.copy(glassEffect = it)) }
            )

            if (settings.glassEffect) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Cam Saydamlık Yoğunluğu", style = MaterialTheme.typography.bodyMedium, color = Color(0xFFCBD5E1))
                    Text(
                        text = "%${(settings.glassOpacity * 100).roundToInt()}",
                        style = MaterialTheme.typography.labelLarge,
                        color = tokens.primary
                    )
                }
                Slider(
                    value = settings.glassOpacity,
                    onValueChange = { onUpdateSettings(settings.copy(glassOpacity = it)) },
                    valueRange = 0.35f..0.95f,
                    colors = SliderDefaults.colors(
                        thumbColor = tokens.primary,
                        activeTrackColor = tokens.primary,
                        inactiveTrackColor = Color.White.copy(alpha = 0.15f)
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            SettingSwitchRow(
                title = "Kenar Işıltısı",
                subtitle = "Kart kenarlarında tema rengiyle ışık çerçevesi",
                checked = settings.edgeGlow,
                onCheckedChange = { onUpdateSettings(settings.copy(edgeGlow = it)) }
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Çerçeve Çizgi Kalınlığı",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BorderThicknessPreset.entries.forEach { thick ->
                    val selected = settings.borderThickness == thick
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(tokens.cornerRadius * 0.6f))
                            .background(
                                if (selected) tokens.primary.copy(alpha = 0.18f)
                                else Color.White.copy(alpha = 0.05f)
                            )
                            .border(
                                width = 1.dp,
                                color = if (selected) tokens.primary else Color.White.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(tokens.cornerRadius * 0.6f)
                            )
                            .clickable { onUpdateSettings(settings.copy(borderThickness = thick)) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = thick.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) tokens.primary else Color(0xFFCBD5E1)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
            Spacer(modifier = Modifier.height(12.dp))

            // Tipografi & Logo Işıltısı
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.TextFields,
                    contentDescription = null,
                    tint = tokens.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Yazı Tipi ve Görünüm",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FontStylePreset.entries.forEach { font ->
                    val selected = settings.fontStyle == font
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(tokens.cornerRadius * 0.6f))
                            .background(
                                if (selected) tokens.primary.copy(alpha = 0.18f)
                                else Color.White.copy(alpha = 0.05f)
                            )
                            .border(
                                width = 1.dp,
                                color = if (selected) tokens.primary else Color.White.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(tokens.cornerRadius * 0.6f)
                            )
                            .clickable { onUpdateSettings(settings.copy(fontStyle = font)) }
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = font.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) tokens.primary else Color(0xFFCBD5E1),
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Arayüz Ölçeği", style = MaterialTheme.typography.titleMedium, color = Color.White)
                Text(
                    text = "%${(settings.uiScale * 100).roundToInt()}",
                    style = MaterialTheme.typography.labelLarge,
                    color = tokens.primary
                )
            }
            Slider(
                value = settings.uiScale,
                onValueChange = { onUpdateSettings(settings.copy(uiScale = it)) },
                valueRange = 0.85f..1.15f,
                colors = SliderDefaults.colors(
                    thumbColor = tokens.primary,
                    activeTrackColor = tokens.primary,
                    inactiveTrackColor = Color.White.copy(alpha = 0.15f)
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Köşe Yumuşaklığı", style = MaterialTheme.typography.titleMedium, color = Color.White)
                Text(
                    text = "${settings.cornerRadius.roundToInt()} dp",
                    style = MaterialTheme.typography.labelLarge,
                    color = tokens.primary
                )
            }
            Slider(
                value = settings.cornerRadius,
                onValueChange = { onUpdateSettings(settings.copy(cornerRadius = it)) },
                valueRange = 8f..28f,
                colors = SliderDefaults.colors(
                    thumbColor = tokens.primary,
                    activeTrackColor = tokens.primary,
                    inactiveTrackColor = Color.White.copy(alpha = 0.15f)
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Başlık Işıltı Şiddeti", style = MaterialTheme.typography.titleMedium, color = Color.White)
                Text(
                    text = "%${(settings.logoGlowIntensity * 100).roundToInt()}",
                    style = MaterialTheme.typography.labelLarge,
                    color = tokens.primary
                )
            }
            Slider(
                value = settings.logoGlowIntensity,
                onValueChange = { onUpdateSettings(settings.copy(logoGlowIntensity = it)) },
                valueRange = 0f..1.2f,
                colors = SliderDefaults.colors(
                    thumbColor = tokens.primary,
                    activeTrackColor = tokens.primary,
                    inactiveTrackColor = Color.White.copy(alpha = 0.15f)
                )
            )

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
            Spacer(modifier = Modifier.height(14.dp))

            // Arka Plan Gradyanı ve Efektleri (5 Mod)
            Text(
                text = "Arka Plan Atmosferi",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BgEffectType.entries.chunked(2).forEach { rowEffects ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowEffects.forEach { effect ->
                            val selected = settings.bgEffect == effect
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(tokens.cornerRadius * 0.6f))
                                    .background(
                                        if (selected) tokens.primary.copy(alpha = 0.18f)
                                        else Color.White.copy(alpha = 0.05f)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (selected) tokens.primary else Color.White.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(tokens.cornerRadius * 0.6f)
                                    )
                                    .clickable { onUpdateSettings(settings.copy(bgEffect = effect)) }
                                    .padding(vertical = 10.dp, horizontal = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = effect.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) tokens.primary else Color(0xFFCBD5E1),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
            Spacer(modifier = Modifier.height(14.dp))

            // Animasyonlu Arka Plan Partikülleri (6 Mod + Yoğunluk + Hız)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = tokens.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Animasyonlu Arka Plan Partikülleri",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ParticleStyle.entries.chunked(2).forEach { rowStyles ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowStyles.forEach { pStyle ->
                            val selected = settings.particleStyle == pStyle
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(tokens.cornerRadius * 0.6f))
                                    .background(
                                        if (selected) tokens.primary.copy(alpha = 0.18f)
                                        else Color.White.copy(alpha = 0.05f)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (selected) tokens.primary else Color.White.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(tokens.cornerRadius * 0.6f)
                                    )
                                    .clickable { onUpdateSettings(settings.copy(particleStyle = pStyle)) }
                                    .padding(vertical = 10.dp, horizontal = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = pStyle.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) tokens.primary else Color(0xFFCBD5E1),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            if (settings.particleStyle != ParticleStyle.NONE) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Partikül Yoğunluğu", style = MaterialTheme.typography.bodyMedium, color = Color(0xFFCBD5E1))
                    Text(
                        text = "%${(settings.particleDensity * 100).roundToInt()}",
                        style = MaterialTheme.typography.labelLarge,
                        color = tokens.primary
                    )
                }
                Slider(
                    value = settings.particleDensity,
                    onValueChange = { onUpdateSettings(settings.copy(particleDensity = it)) },
                    valueRange = 0.4f..1.8f,
                    colors = SliderDefaults.colors(
                        thumbColor = tokens.primary,
                        activeTrackColor = tokens.primary,
                        inactiveTrackColor = Color.White.copy(alpha = 0.15f)
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Partikül Akış Hızı", style = MaterialTheme.typography.bodyMedium, color = Color(0xFFCBD5E1))
                    Text(
                        text = "${String.format("%.1f", settings.particleSpeed)}x",
                        style = MaterialTheme.typography.labelLarge,
                        color = tokens.primary
                    )
                }
                Slider(
                    value = settings.particleSpeed,
                    onValueChange = { onUpdateSettings(settings.copy(particleSpeed = it)) },
                    valueRange = 0.4f..2.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = tokens.primary,
                        activeTrackColor = tokens.primary,
                        inactiveTrackColor = Color.White.copy(alpha = 0.15f)
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = onResetVisualDefaults,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(tokens.cornerRadius * 0.7f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
            ) {
                Icon(
                    imageVector = Icons.Rounded.RestartAlt,
                    contentDescription = null,
                    tint = Color(0xFFCBD5E1),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Tema Ayarlarını Varsayılana Sıfırla", color = Color(0xFFCBD5E1))
            }
        }

        // ============================================================
        // KATEGORİ 2: SİSTEM VE GÜNCELLEMELER
        // ============================================================
        IllusionCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.SystemUpdate,
                    contentDescription = null,
                    tint = tokens.primary
                )
                Text(
                    text = "Sistem ve Güncellemeler",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            SettingSwitchRow(
                title = "Açılışta Otomatik Güncelleme Kontrolü",
                subtitle = "Uygulama başlatıldığında GitHub Releases kontrol edilir",
                checked = settings.autoCheckUpdates,
                onCheckedChange = { onUpdateSettings(settings.copy(autoCheckUpdates = it)) }
            )

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Yüklü Uygulama Sürümü", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF94A3B8))
                Text(
                    text = "v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            if (latestRelease != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("GitHub Son Sürüm", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF94A3B8))
                    Text(
                        text = latestRelease.tagName,
                        style = MaterialTheme.typography.labelLarge,
                        color = tokens.primary
                    )
                }
            }

            if (!updateStatusMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = updateStatusMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (updateAvailable) tokens.primary else Color(0xFFCBD5E1)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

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
                    text = "APK İndiriliyor... %${(downloadProgress * 100).toInt()}",
                    style = MaterialTheme.typography.labelMedium,
                    color = tokens.primary
                )
            } else {
                OutlinedButton(
                    onClick = onManualCheckUpdate,
                    enabled = !isCheckingUpdate,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(tokens.cornerRadius * 0.7f),
                    border = BorderStroke(1.dp, tokens.primary)
                ) {
                    if (isCheckingUpdate) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = tokens.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Denetleniyor...", color = tokens.primary)
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            tint = tokens.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Güncellemeleri Şimdi Denetle", color = tokens.primary)
                    }
                }

                if (updateAvailable && latestRelease?.apkDownloadUrl != null) {
                    Spacer(modifier = Modifier.height(10.dp))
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
                        Text("Yeni Sürümü İndir ve Kur (${latestRelease.tagName})")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val tokens = LocalIllusionTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = Color.White)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF94A3B8))
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF041014),
                checkedTrackColor = tokens.primary,
                uncheckedThumbColor = Color(0xFF94A3B8),
                uncheckedTrackColor = Color.White.copy(alpha = 0.12f)
            )
        )
    }
}

@Composable
private fun ColorDot(
    color: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(color)
            .border(
                width = if (selected) 2.5.dp else 1.dp,
                color = if (selected) Color.White else Color.White.copy(alpha = 0.25f),
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = Color(0xFF041014),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
