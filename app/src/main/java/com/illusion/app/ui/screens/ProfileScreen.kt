package com.illusion.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.unit.sp
import com.illusion.app.model.AppSettingsState
import com.illusion.app.ui.components.IllusionCard
import com.illusion.app.ui.theme.LocalIllusionTokens

@Composable
fun ProfileScreen(
    settings: AppSettingsState,
    onSaveProfile: (String, String) -> Unit,
    onLogout: () -> Unit
) {
    val tokens = LocalIllusionTokens.current
    var nameInput by remember(settings.userName) { mutableStateOf(settings.userName) }
    var taglineInput by remember(settings.userTagline) { mutableStateOf(settings.userTagline) }
    var savedFeedback by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text(
            text = "Profilim",
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White
        )

        IllusionCard(accentHighlight = true) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(CircleShape)
                        .background(tokens.primary.copy(alpha = 0.16f))
                        .border(1.5.dp, tokens.primary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = nameInput.trim().firstOrNull()?.uppercase() ?: "I",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = tokens.primary
                    )
                }

                Column {
                    Text(
                        text = nameInput.ifBlank { "Kullanıcı" },
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    Text(
                        text = taglineInput.ifBlank { "Illusion Yerel Çalışma Alanı" },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF94A3B8)
                    )
                }
            }
        }

        IllusionCard {
            Text(
                text = "Profil Bilgilerini Düzenle",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = nameInput,
                onValueChange = {
                    nameInput = it
                    savedFeedback = false
                },
                label = { Text("Görünen Ad") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(tokens.cornerRadius * 0.7f),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = tokens.primary,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.16f),
                    focusedLabelColor = tokens.primary,
                    unfocusedLabelColor = Color(0xFF94A3B8),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = taglineInput,
                onValueChange = {
                    taglineInput = it
                    savedFeedback = false
                },
                label = { Text("Durum / Alt Başlık") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(tokens.cornerRadius * 0.7f),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = tokens.primary,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.16f),
                    focusedLabelColor = tokens.primary,
                    unfocusedLabelColor = Color(0xFF94A3B8),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    onSaveProfile(
                        nameInput.trim().ifBlank { "Kullanıcı" },
                        taglineInput.trim().ifBlank { "Illusion Yerel Çalışma Alanı" }
                    )
                    savedFeedback = true
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(tokens.cornerRadius * 0.7f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = tokens.primary,
                    contentColor = Color(0xFF041014)
                )
            ) {
                if (savedFeedback) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Kaydedildi", style = MaterialTheme.typography.labelLarge)
                } else {
                    Text("Profili Kaydet", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // Oturum Yönetimi (Çıkış Yap)
        IllusionCard {
            Text(
                text = "Hesap ve Oturum",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Oturumunuz aktif olarak korunuyor. Farklı bir hesaba geçmek için çıkış yapabilirsiniz.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF94A3B8)
            )
            Spacer(modifier = Modifier.height(14.dp))
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(tokens.cornerRadius * 0.7f),
                border = BorderStroke(1.dp, Color(0xFFF87171).copy(alpha = 0.65f))
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                    contentDescription = null,
                    tint = Color(0xFFF87171),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Oturumu Kapat (Çıkış Yap)",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFFF87171)
                )
            }
        }
    }
}
