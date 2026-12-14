package com.illusion.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.illusion.app.data.PreferencesRepository
import com.illusion.app.model.AppScreen
import com.illusion.app.network.GitHubUpdateManager
import com.illusion.app.ui.components.IllusionBackground
import com.illusion.app.ui.screens.AuthScreen
import com.illusion.app.ui.screens.HomeScreen
import com.illusion.app.ui.screens.ProfileScreen
import com.illusion.app.ui.screens.SettingsScreen
import com.illusion.app.ui.theme.IllusionTheme
import com.illusion.app.ui.theme.LocalIllusionTokens
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IllusionRootApp()
        }
    }
}

@Composable
fun IllusionRootApp() {
    val context = LocalContext.current
    val repo = remember { PreferencesRepository(context) }
    val scope = rememberCoroutineScope()

    var activeAccount by remember { mutableStateOf(repo.getActiveSessionUser()) }
    var settings by remember { mutableStateOf(repo.loadSettings()) }
    var currentScreen by remember { mutableStateOf(AppScreen.HOME) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    var latestRelease by remember { mutableStateOf(repo.loadCachedRelease()) }
    var isCheckingUpdate by remember { mutableStateOf(false) }
    var isDownloading by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableFloatStateOf(0f) }
    var updateStatusMessage by remember { mutableStateOf<String?>(null) }

    val updateAvailable = remember(latestRelease) {
        latestRelease?.let {
            GitHubUpdateManager.isNewerVersion(it.tagName, BuildConfig.VERSION_NAME)
        } ?: false
    }

    fun checkUpdates(isManual: Boolean) {
        if (isCheckingUpdate) return
        scope.launch {
            isCheckingUpdate = true
            if (isManual) updateStatusMessage = "GitHub Releases kontrol ediliyor..."
            val result = GitHubUpdateManager.fetchLatestRelease()
            result.onSuccess { release ->
                latestRelease = release
                repo.saveCachedRelease(release)
                val hasNew = GitHubUpdateManager.isNewerVersion(release.tagName, BuildConfig.VERSION_NAME)
                updateStatusMessage = if (hasNew) {
                    "Yeni sürüm bulundu: ${release.tagName}"
                } else if (isManual) {
                    "Uygulama güncel (v${BuildConfig.VERSION_NAME})."
                } else {
                    null
                }
            }.onFailure { err ->
                if (isManual) {
                    updateStatusMessage = "Kontrol başarısız: ${err.localizedMessage ?: "Bağlantı hatası"}"
                }
            }
            isCheckingUpdate = false
        }
    }

    fun triggerDownloadAndInstall() {
        val rel = latestRelease ?: return
        val url = rel.apkDownloadUrl ?: run {
            updateStatusMessage = "Bu sürümde indirilebilir APK dosyası bulunamadı."
            return
        }
        if (isDownloading) return

        scope.launch {
            isDownloading = true
            downloadProgress = 0f
            updateStatusMessage = "APK indiriliyor..."
            val dlResult = GitHubUpdateManager.downloadApk(
                context = context,
                downloadUrl = url,
                fileName = rel.apkFileName ?: "illusion-${rel.tagName}.apk",
                onProgress = { progress -> downloadProgress = progress }
            )
            isDownloading = false
            dlResult.onSuccess { file ->
                updateStatusMessage = "Kurulum ekranı açılıyor..."
                val launched = GitHubUpdateManager.installApk(context, file)
                if (!launched) {
                    updateStatusMessage = "Lütfen bilinmeyen uygulama yükleme iznini verip tekrar dokunun."
                }
            }.onFailure { err ->
                updateStatusMessage = "İndirme başarısız: ${err.localizedMessage ?: "Bilinmeyen hata"}"
            }
        }
    }

    LaunchedEffect(activeAccount) {
        if (activeAccount != null && settings.autoCheckUpdates) {
            checkUpdates(isManual = false)
        }
    }

    IllusionTheme(settings = settings) {
        val tokens = LocalIllusionTokens.current

        // Oturum açık değilse Kayıt Ol / Giriş Yap ekranını göster
        if (activeAccount == null) {
            AuthScreen(
                onLogin = { user, pass -> repo.loginAccount(user, pass) },
                onRegister = { user, pass -> repo.registerAccount(user, pass) },
                onAuthenticated = { account ->
                    activeAccount = account
                    settings = settings.copy(
                        userName = account.username,
                        userTagline = account.tagline
                    )
                    currentScreen = AppScreen.HOME
                }
            )
            return@IllusionTheme
        }

        BackHandler(enabled = drawerState.isOpen || currentScreen != AppScreen.HOME) {
            when {
                drawerState.isOpen -> scope.launch { drawerState.close() }
                currentScreen != AppScreen.HOME -> currentScreen = AppScreen.HOME
            }
        }

        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet(
                    modifier = Modifier.width(285.dp),
                    drawerContainerColor = tokens.surface,
                    drawerContentColor = Color.White
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 20.dp)
                    ) {
                        Text(
                            text = "ILLUSION",
                            style = TextStyle(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Color.White, tokens.primary)
                                ),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 4.sp
                            ),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Sadece Ana Sayfa ve Profilim sekmeleri
                        DrawerNavItem(
                            icon = Icons.Rounded.Home,
                            label = "Ana Sayfa",
                            selected = currentScreen == AppScreen.HOME,
                            onClick = {
                                currentScreen = AppScreen.HOME
                                scope.launch { drawerState.close() }
                            }
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        DrawerNavItem(
                            icon = Icons.Rounded.Person,
                            label = "Profilim",
                            selected = currentScreen == AppScreen.PROFILE,
                            onClick = {
                                currentScreen = AppScreen.PROFILE
                                scope.launch { drawerState.close() }
                            }
                        )

                        Spacer(modifier = Modifier.weight(1f))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                        Spacer(modifier = Modifier.height(10.dp))

                        // Alt bar: Sürüm + Çıkış ikonu + Ayarlar dişli ikonu
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "v${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFF94A3B8)
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFFF87171).copy(alpha = 0.10f))
                                        .border(
                                            width = 1.dp,
                                            color = Color(0xFFF87171).copy(alpha = 0.35f),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable {
                                            scope.launch { drawerState.close() }
                                            repo.logoutSession()
                                            activeAccount = null
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                                        contentDescription = "Çıkış Yap",
                                        tint = Color(0xFFF87171),
                                        modifier = Modifier.size(19.dp)
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (currentScreen == AppScreen.SETTINGS)
                                                tokens.primary.copy(alpha = 0.20f)
                                            else Color.White.copy(alpha = 0.06f)
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (currentScreen == AppScreen.SETTINGS)
                                                tokens.primary
                                            else Color.White.copy(alpha = 0.10f),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable {
                                            currentScreen = AppScreen.SETTINGS
                                            scope.launch { drawerState.close() }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Settings,
                                        contentDescription = "Ayarlar",
                                        tint = if (currentScreen == AppScreen.SETTINGS) tokens.primary else Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        ) {
            IllusionBackground {
                Scaffold(
                    containerColor = Color.Transparent,
                    topBar = {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { scope.launch { drawerState.open() } }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Menu,
                                    contentDescription = "Menü",
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (currentScreen) {
                            AppScreen.HOME -> HomeScreen(
                                userName = settings.userName,
                                latestRelease = latestRelease,
                                isCheckingUpdate = isCheckingUpdate,
                                updateAvailable = updateAvailable,
                                isDownloading = isDownloading,
                                downloadProgress = downloadProgress,
                                updateStatusMessage = updateStatusMessage,
                                onRefreshRelease = { checkUpdates(isManual = true) },
                                onInstallUpdate = { triggerDownloadAndInstall() }
                            )

                            AppScreen.PROFILE -> ProfileScreen(
                                settings = settings,
                                onSaveProfile = { newName, newTagline ->
                                    repo.updateActiveAccountProfile(newName, newTagline)
                                    val updated = settings.copy(
                                        userName = newName,
                                        userTagline = newTagline
                                    )
                                    settings = updated
                                    repo.saveSettings(updated)
                                },
                                onLogout = {
                                    repo.logoutSession()
                                    activeAccount = null
                                }
                            )

                            AppScreen.SETTINGS -> SettingsScreen(
                                settings = settings,
                                onUpdateSettings = { updated ->
                                    settings = updated
                                    repo.saveSettings(updated)
                                },
                                latestRelease = latestRelease,
                                isCheckingUpdate = isCheckingUpdate,
                                updateAvailable = updateAvailable,
                                isDownloading = isDownloading,
                                downloadProgress = downloadProgress,
                                updateStatusMessage = updateStatusMessage,
                                onManualCheckUpdate = { checkUpdates(isManual = true) },
                                onInstallUpdate = { triggerDownloadAndInstall() }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerNavItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val tokens = LocalIllusionTokens.current
    val shape = RoundedCornerShape(tokens.cornerRadius * 0.7f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                if (selected) tokens.primary.copy(alpha = 0.16f)
                else Color.Transparent
            )
            .border(
                width = 1.dp,
                color = if (selected) tokens.primary.copy(alpha = 0.5f) else Color.Transparent,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) tokens.primary else Color(0xFF94A3B8),
            modifier = Modifier.size(21.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = if (selected) Color.White else Color(0xFFCBD5E1)
        )
    }
}
