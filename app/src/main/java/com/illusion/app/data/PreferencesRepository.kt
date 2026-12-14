package com.illusion.app.data

import android.content.Context
import com.illusion.app.model.AppSettingsState
import com.illusion.app.model.BgEffectType
import com.illusion.app.model.BorderThicknessPreset
import com.illusion.app.model.FontStylePreset
import com.illusion.app.model.ParticleStyle
import com.illusion.app.model.ReleaseInfo
import com.illusion.app.model.UserAccount
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest

class PreferencesRepository(context: Context) {
    private val prefs = context.getSharedPreferences("illusion_native_prefs", Context.MODE_PRIVATE)

    private fun hashPassword(raw: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun loadAllAccounts(): MutableList<UserAccount> {
        val raw = prefs.getString("registered_accounts_json", "[]") ?: "[]"
        val list = mutableListOf<UserAccount>()
        runCatching {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    UserAccount(
                        username = obj.getString("username"),
                        passwordHash = obj.getString("passwordHash"),
                        tagline = obj.optString("tagline", "Illusion Yerel Çalışma Alanı"),
                        createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }
        }
        return list
    }

    private fun saveAllAccounts(accounts: List<UserAccount>) {
        val arr = JSONArray()
        accounts.forEach { acc ->
            arr.put(
                JSONObject().apply {
                    put("username", acc.username)
                    put("passwordHash", acc.passwordHash)
                    put("tagline", acc.tagline)
                    put("createdAt", acc.createdAt)
                }
            )
        }
        prefs.edit().putString("registered_accounts_json", arr.toString()).apply()
    }

    fun getActiveSessionUser(): UserAccount? {
        val activeUsername = prefs.getString("active_session_username", null) ?: return null
        return loadAllAccounts().find { it.username.equals(activeUsername, ignoreCase = true) }
    }

    fun registerAccount(username: String, password: String): Result<UserAccount> {
        val cleanName = username.trim()
        if (cleanName.length < 3) {
            return Result.failure(IllegalArgumentException("Kullanıcı adı en az 3 karakter olmalıdır."))
        }
        if (password.length < 4) {
            return Result.failure(IllegalArgumentException("Şifre en az 4 karakter olmalıdır."))
        }

        val accounts = loadAllAccounts()
        if (accounts.any { it.username.equals(cleanName, ignoreCase = true) }) {
            return Result.failure(IllegalStateException("Bu kullanıcı adı zaten kayıtlı."))
        }

        val newAccount = UserAccount(
            username = cleanName,
            passwordHash = hashPassword(password)
        )
        accounts.add(newAccount)
        saveAllAccounts(accounts)

        prefs.edit()
            .putString("active_session_username", newAccount.username)
            .putString("user_name", newAccount.username)
            .putString("user_tagline", newAccount.tagline)
            .apply()

        return Result.success(newAccount)
    }

    fun loginAccount(username: String, password: String): Result<UserAccount> {
        val cleanName = username.trim()
        if (cleanName.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Kullanıcı adı ve şifre boş bırakılamaz."))
        }

        val accounts = loadAllAccounts()
        val found = accounts.find { it.username.equals(cleanName, ignoreCase = true) }
            ?: return Result.failure(IllegalStateException("Kayıtlı kullanıcı bulunamadı."))

        if (found.passwordHash != hashPassword(password)) {
            return Result.failure(IllegalStateException("Şifre hatalı."))
        }

        prefs.edit()
            .putString("active_session_username", found.username)
            .putString("user_name", found.username)
            .putString("user_tagline", found.tagline)
            .apply()

        return Result.success(found)
    }

    fun updateActiveAccountProfile(newDisplayName: String, newTagline: String) {
        val currentSession = prefs.getString("active_session_username", null)
        val cleanName = newDisplayName.trim().ifBlank { "Kullanıcı" }
        val cleanTagline = newTagline.trim().ifBlank { "Illusion Yerel Çalışma Alanı" }

        if (currentSession != null) {
            val accounts = loadAllAccounts()
            val idx = accounts.indexOfFirst { it.username.equals(currentSession, ignoreCase = true) }
            if (idx >= 0) {
                accounts[idx] = accounts[idx].copy(username = cleanName, tagline = cleanTagline)
                saveAllAccounts(accounts)
                prefs.edit().putString("active_session_username", cleanName).apply()
            }
        }

        prefs.edit()
            .putString("user_name", cleanName)
            .putString("user_tagline", cleanTagline)
            .apply()
    }

    fun logoutSession() {
        prefs.edit().remove("active_session_username").apply()
    }

    fun loadSettings(): AppSettingsState {
        val effectName = prefs.getString("bg_effect", BgEffectType.RADIAL_GLOW.name) ?: BgEffectType.RADIAL_GLOW.name
        val effect = runCatching { BgEffectType.valueOf(effectName) }.getOrDefault(BgEffectType.RADIAL_GLOW)

        val pStyleName = prefs.getString("particle_style", ParticleStyle.FLOATING_ORBS.name) ?: ParticleStyle.FLOATING_ORBS.name
        val pStyle = runCatching { ParticleStyle.valueOf(pStyleName) }.getOrDefault(ParticleStyle.FLOATING_ORBS)

        val fStyleName = prefs.getString("font_style", FontStylePreset.MODERN_SANS.name) ?: FontStylePreset.MODERN_SANS.name
        val fStyle = runCatching { FontStylePreset.valueOf(fStyleName) }.getOrDefault(FontStylePreset.MODERN_SANS)

        val bThickName = prefs.getString("border_thickness", BorderThicknessPreset.NORMAL.name) ?: BorderThicknessPreset.NORMAL.name
        val bThick = runCatching { BorderThicknessPreset.valueOf(bThickName) }.getOrDefault(BorderThicknessPreset.NORMAL)

        val session = getActiveSessionUser()

        return AppSettingsState(
            userName = session?.username ?: (prefs.getString("user_name", "Kullanıcı") ?: "Kullanıcı"),
            userTagline = session?.tagline ?: (prefs.getString("user_tagline", "Illusion Yerel Çalışma Alanı") ?: "Illusion Yerel Çalışma Alanı"),
            presetId = prefs.getString("preset_id", "black_cyan") ?: "black_cyan",
            useCustomColors = prefs.getBoolean("use_custom_colors", false),
            customPrimaryHex = prefs.getLong("custom_primary", 0xFF00D8EB),
            customSecondaryHex = prefs.getLong("custom_secondary", 0xFF007791),
            glassEffect = prefs.getBoolean("glass_effect", true),
            glassOpacity = prefs.getFloat("glass_opacity", 0.72f),
            edgeGlow = prefs.getBoolean("edge_glow", true),
            borderThickness = bThick,
            uiScale = prefs.getFloat("ui_scale", 1.0f),
            cornerRadius = prefs.getFloat("corner_radius", 18f),
            fontStyle = fStyle,
            logoGlowIntensity = prefs.getFloat("logo_glow_intensity", 0.75f),
            bgEffect = effect,
            particleStyle = pStyle,
            particleDensity = prefs.getFloat("particle_density", 1.0f),
            particleSpeed = prefs.getFloat("particle_speed", 1.0f),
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
            .putFloat("glass_opacity", s.glassOpacity)
            .putBoolean("edge_glow", s.edgeGlow)
            .putString("border_thickness", s.borderThickness.name)
            .putFloat("ui_scale", s.uiScale)
            .putFloat("corner_radius", s.cornerRadius)
            .putString("font_style", s.fontStyle.name)
            .putFloat("logo_glow_intensity", s.logoGlowIntensity)
            .putString("bg_effect", s.bgEffect.name)
            .putString("particle_style", s.particleStyle.name)
            .putFloat("particle_density", s.particleDensity)
            .putFloat("particle_speed", s.particleSpeed)
            .putBoolean("auto_check_updates", s.autoCheckUpdates)
            .apply()
    }

    fun resetVisualSettings(currentName: String, currentTagline: String): AppSettingsState {
        val defaults = AppSettingsState(
            userName = currentName,
            userTagline = currentTagline
        )
        saveSettings(defaults)
        return defaults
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
