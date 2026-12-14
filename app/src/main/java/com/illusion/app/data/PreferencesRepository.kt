package com.illusion.app.data

import android.content.Context
import com.illusion.app.model.AppSettingsState
import com.illusion.app.model.BgEffectType
import com.illusion.app.model.ReleaseInfo

class PreferencesRepository(context: Context) {
    private val prefs = context.getSharedPreferences("illusion_native_prefs", Context.MODE_PRIVATE)

    fun loadSettings(): AppSettingsState {
        val effectName = prefs.getString("bg_effect", BgEffectType.RADIAL_GLOW.name) ?: BgEffectType.RADIAL_GLOW.name
        val effect = runCatching { BgEffectType.valueOf(effectName) }.getOrDefault(BgEffectType.RADIAL_GLOW)
        return AppSettingsState(
            userName = prefs.getString("user_name", "Kullanıcı") ?: "Kullanıcı",
            userTagline = prefs.getString("user_tagline", "Illusion Yerel Çalışma Alanı") ?: "Illusion Yerel Çalışma Alanı",
            presetId = prefs.getString("preset_id", "black_cyan") ?: "black_cyan",
            useCustomColors = prefs.getBoolean("use_custom_colors", false),
            customPrimaryHex = prefs.getLong("custom_primary", 0xFF00D8EB),
            customSecondaryHex = prefs.getLong("custom_secondary", 0xFF007791),
            glassEffect = prefs.getBoolean("glass_effect", true),
            edgeGlow = prefs.getBoolean("edge_glow", true),
            uiScale = prefs.getFloat("ui_scale", 1.0f),
            cornerRadius = prefs.getFloat("corner_radius", 18f),
            bgEffect = effect,
            autoCheckUpdates = prefs.getBoolean("auto_check_updates", true)
        )
    }

    fun saveSettings(s: AppSettingsState) {
        prefs.edit()
            .putString("user_name", s.userName)
            .putString("user_tagline", s.userTagline)
            .putString("preset_id", s.presetId)
            .putBoolean("use_custom_colors", s.useCustomColors)
            .putLong("custom_primary", s.customPrimaryHex)
            .putLong("custom_secondary", s.customSecondaryHex)
            .putBoolean("glass_effect", s.glassEffect)
            .putBoolean("edge_glow", s.edgeGlow)
            .putFloat("ui_scale", s.uiScale)
            .putFloat("corner_radius", s.cornerRadius)
            .putString("bg_effect", s.bgEffect.name)
            .putBoolean("auto_check_updates", s.autoCheckUpdates)
            .apply()
    }

    fun saveCachedRelease(release: ReleaseInfo) {
        prefs.edit()
            .putString("cached_rel_tag", release.tagName)
            .putString("cached_rel_title", release.title)
            .putString("cached_rel_body", release.body)
            .putString("cached_rel_date", release.publishedAt)
            .putString("cached_rel_url", release.apkDownloadUrl)
            .putString("cached_rel_file", release.apkFileName)
            .apply()
    }

    fun loadCachedRelease(): ReleaseInfo? {
        val tag = prefs.getString("cached_rel_tag", null) ?: return null
        return ReleaseInfo(
            tagName = tag,
            title = prefs.getString("cached_rel_title", tag) ?: tag,
            body = prefs.getString("cached_rel_body", "") ?: "",
            publishedAt = prefs.getString("cached_rel_date", "") ?: "",
            apkDownloadUrl = prefs.getString("cached_rel_url", null),
            apkFileName = prefs.getString("cached_rel_file", null)
        )
    }
}
