package com.illusion.app.model

enum class AppScreen {
    HOME,
    PROFILE,
    SETTINGS
}

enum class BgEffectType(val label: String) {
    RADIAL_GLOW("Radyal Işıltı"),
    AMBIENT_MESH("Derin Gradyan"),
    PURE_DARK("Saf Karanlık")
}

enum class ParticleStyle(val label: String) {
    NONE("Kapalı"),
    FLOATING_ORBS("Yüzen Küreler"),
    STARFIELD("Yıldız Tozu"),
    CONSTELLATION("Ağ Bağlantısı")
}

data class UserAccount(
    val username: String,
    val passwordHash: String,
    val tagline: String = "Illusion Yerel Çalışma Alanı",
    val createdAt: Long = System.currentTimeMillis()
)

data class ThemePreset(
    val id: String,
    val name: String,
    val bgHex: Long,
    val surfaceHex: Long,
    val primaryHex: Long,
    val secondaryHex: Long
)

val BuiltInPresets = listOf(
    ThemePreset(
        id = "black_cyan",
        name = "Siyah & Cam Göbeği",
        bgHex = 0xFF07090D,
        surfaceHex = 0xFF0F131A,
        primaryHex = 0xFF00D8EB,
        secondaryHex = 0xFF007791
    ),
    ThemePreset(
        id = "oled_blue",
        name = "Saf OLED Mavi",
        bgHex = 0xFF000000,
        surfaceHex = 0xFF090D16,
        primaryHex = 0xFF3B82F6,
        secondaryHex = 0xFF1D4ED8
    ),
    ThemePreset(
        id = "dark_slate",
        name = "Koyu Arduvaz",
        bgHex = 0xFF0B0F14,
        surfaceHex = 0xFF151C24,
        primaryHex = 0xFF94A3B8,
        secondaryHex = 0xFF475569
    ),
    ThemePreset(
        id = "emerald_dark",
        name = "Zümrüt Koyu",
        bgHex = 0xFF060D0B,
        surfaceHex = 0xFF0D1A16,
        primaryHex = 0xFF10B981,
        secondaryHex = 0xFF047857
    ),
    ThemePreset(
        id = "night_indigo",
        name = "Gece İndigo",
        bgHex = 0xFF070712,
        surfaceHex = 0xFF101024,
        primaryHex = 0xFF818CF8,
        secondaryHex = 0xFF4F46E5
    ),
    ThemePreset(
        id = "amber_dark",
        name = "Kehribar Koyu",
        bgHex = 0xFF0D0A06,
        surfaceHex = 0xFF1A140C,
        primaryHex = 0xFFF59E0B,
        secondaryHex = 0xFFB45309
    )
)

data class AppSettingsState(
    val userName: String = "Kullanıcı",
    val userTagline: String = "Illusion Yerel Çalışma Alanı",
    val presetId: String = "black_cyan",
    val useCustomColors: Boolean = false,
    val customPrimaryHex: Long = 0xFF00D8EB,
    val customSecondaryHex: Long = 0xFF007791,
    val glassEffect: Boolean = true,
    val edgeGlow: Boolean = true,
    val uiScale: Float = 1.0f,
    val cornerRadius: Float = 18f,
    val bgEffect: BgEffectType = BgEffectType.RADIAL_GLOW,
    val particleStyle: ParticleStyle = ParticleStyle.FLOATING_ORBS,
    val particleDensity: Float = 1.0f,
    val autoCheckUpdates: Boolean = true
) {
    val activePreset: ThemePreset
        get() = BuiltInPresets.find { it.id == presetId } ?: BuiltInPresets.first()

    val primaryColorValue: Long
        get() = if (useCustomColors) customPrimaryHex else activePreset.primaryHex

    val secondaryColorValue: Long
        get() = if (useCustomColors) customSecondaryHex else activePreset.secondaryHex

    val backgroundColorValue: Long
        get() = activePreset.bgHex

    val surfaceColorValue: Long
        get() = activePreset.surfaceHex
}

data class ReleaseInfo(
    val tagName: String,
    val title: String,
    val body: String,
    val publishedAt: String,
    val apkDownloadUrl: String?,
    val apkFileName: String?
)
