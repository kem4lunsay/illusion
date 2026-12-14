package com.illusion.app
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material.icons.rounded.Info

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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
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

        var showAboutDialog by remember { mutableStateOf(false) }
        ModalNavigationDrawer(
            drawerState = drawerState,
            scrimColor = Color.Black.copy(alpha = 0.50f),
            drawerContent = {
                // Tam Opak Yan Menü: Sol, üst ve alt çizgiler kaldırıldı, sadece sağ kenar çizgisi bırakıldı
                ModalDrawerSheet(
                    modifier = Modifier
                        .width(280.dp)
                        .fillMaxHeight()
                        .drawBehind {
                            val strokeWidth = 1.dp.toPx()
                            drawLine(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        tokens.primary.copy(alpha = 0.55f),
                                        tokens.secondary.copy(alpha = 0.35f),
                                        tokens.primary.copy(alpha = 0.55f)
                                    )
                                ),
                                start = Offset(size.width - strokeWidth / 2f, 0f),
                                end = Offset(size.width - strokeWidth / 2f, size.height),
                                strokeWidth = strokeWidth
                            )
                        
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { showAboutDialog = true },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0D0D12))
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                                shape = CircleShape
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = "Uygulama Hakkında",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                if (showAboutDialog) {
                    AlertDialog(
                        onDismissRequest = { showAboutDialog = false },
                        containerColor = Color(0xFF07070B),
                        titleContentColor = Color.White,
                        textContentColor = Color(0xFFB4B8CC),
                        title = {
                            Text(
                                text = "illusion",
                                fontWeight = FontWeight.Bold
                            )
                        },
                        text = {
                            Text(
                                text = "Sürüm 3.1.3\nÇevrimdışı kişisel çalışma ve not alanı."
                            )
                        },
                        confirmButton = {
                            TextButton(onClick = { showAboutDialog = false }) {
                                Text(
                                    text = "Kapat",
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    )
                }
},
                    drawerShape = RectangleShape,
                    drawerContainerColor = Color(0xFF050507),
                    drawerContentColor = Color.White
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 18.dp)
                    ) {
                        // Marka Başlığı
                        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                            Text(
                                text = "ILLUSION",
                                style = TextStyle(
                                    fontFamily = tokens.fontFamily,
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(Color.White, tokens.primary)
                                    ),
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 4.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .width(48.dp)
                                    .height(2.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(tokens.primary.copy(alpha = 0.8f))
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Kompakt Kullanıcı Kimlik Kartı
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(tokens.cornerRadius * 0.75f))
                                .background(Color.White.copy(alpha = 0.05f))
                                .border(
                                    width = 1.dp,
                                    color = Color.White.copy(alpha = 0.08f),
                                    shape = RoundedCornerShape(tokens.cornerRadius * 0.75f)
                                )
                                .clickable {
                                    currentScreen = AppScreen.PROFILE
                                    scope.launch { drawerState.close() }
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(tokens.primary.copy(alpha = 0.18f))
                                    .border(1.dp, tokens.primary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = settings.userName.trim().firstOrNull()?.uppercase() ?: "I",
                                    fontWeight = FontWeight.Bold,
                                    color = tokens.primary
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = settings.userName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    maxLines = 1
                                )
                                Text(
                                    text = settings.userTagline,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFF94A3B8),
                                    maxLines = 1
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Ana Sayfa Sekmesi
                        DrawerNavItem(
                            icon = Icons.Rounded.Home,
                            label = "Ana Sayfa",
                            selected = currentScreen == AppScreen.HOME,
                            onClick = {
                                currentScreen = AppScreen.HOME
                                scope.launch { drawerState.close() }
                            }
                        )

                        Spacer(modifier = Modifier.weight(1f))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                        Spacer(modifier = Modifier.height(12.dp))

                        // Alt bar: Sürüm + Çıkış + Ayarlar dişli ikonu
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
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
                                        .size(40.dp)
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
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (currentScreen == AppScreen.SETTINGS)
                                                tokens.primary.copy(alpha = 0.22f)
                                            else Color.White.copy(alpha = 0.06f)
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (currentScreen == AppScreen.SETTINGS)
                                                tokens.primary
                                            else Color.White.copy(alpha = 0.12f),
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
                                        modifier = Modifier.size(19.dp)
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
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Sol üst: Yan menü butonu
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

                            // En üst sağ köşe: Sadece Profilim simgesi
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (currentScreen == AppScreen.PROFILE)
                                            tokens.primary.copy(alpha = 0.22f)
                                        else tokens.surface.copy(alpha = 0.65f)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (currentScreen == AppScreen.PROFILE)
                                            tokens.primary
                                        else tokens.primary.copy(alpha = 0.40f),
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        currentScreen = if (currentScreen == AppScreen.PROFILE) {
                                            AppScreen.HOME
                                        } else {
                                            AppScreen.PROFILE
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = "Profilim",
                                    tint = if (currentScreen == AppScreen.PROFILE) tokens.primary else Color.White,
                                    modifier = Modifier.size(21.dp)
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
                                onResetVisualDefaults = {
                                    settings = repo.resetVisualSettings(
                                        currentName = settings.userName,
                                        currentTagline = settings.userTagline
                                    )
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
                if (selected) tokens.primary.copy(alpha = 0.18f)
                else Color.Transparent
            )
            .border(
                width = 1.dp,
                color = if (selected) tokens.primary.copy(alpha = 0.55f) else Color.Transparent,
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
