package com.illusion.app

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private var pendingApkFile: File? = null

    companion object {
        private const val DEFAULT_GITHUB_REPO = "kem4lunsay/illusion"
        private const val PREFS_NAME = "illusion_prefs"
        private const val KEY_GITHUB_REPO = "github_repo"
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = true
            settings.cacheMode = WebSettings.LOAD_DEFAULT
            webViewClient = WebViewClient()
            webChromeClient = WebChromeClient()
            addJavascriptInterface(AppBridge(), "AndroidBridge")
        }

        setContentView(webView)
        webView.loadUrl("file:///android_asset/index.html")

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack()
                } else {
                    finish()
                }
            }
        })
    }

    override fun onResume() {
        super.onResume()
        val apk = pendingApkFile
        if (apk != null && apk.exists()) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || packageManager.canRequestPackageInstalls()) {
                pendingApkFile = null
                installApkFile(apk)
            }
        }
    }

    private fun getSavedRepo(): String {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getString(KEY_GITHUB_REPO, "") ?: ""
        return if (saved.isNotBlank()) saved.trim() else DEFAULT_GITHUB_REPO.trim()
    }

    private fun saveRepo(repo: String) {
        val cleaned = repo.trim()
            .removePrefix("https://github.com/")
            .removePrefix("http://github.com/")
            .trim('/')
        getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_GITHUB_REPO, cleaned)
            .apply()
    }

    private fun getCurrentVersionName(): String {
        return try {
            val pInfo = packageManager.getPackageInfo(packageName, 0)
            pInfo.versionName ?: "1.0.1"
        } catch (e: Exception) {
            "1.0.1"
        }
    }

    private fun notifyWebUpdate(state: String, message: String, progress: Int = 0) {
        val safeMsg = JSONObject.quote(message)
        runOnUiThread {
            webView.evaluateJavascript(
                "if (window.onUpdateState) window.onUpdateState('$state', $safeMsg, $progress);",
                null
            )
        }
    }

    private fun isNewerVersion(remote: String, current: String): Boolean {
        val rParts = remote.trim().removePrefix("v").removePrefix("V").split(".")
            .map { it.filter { ch -> ch.isDigit() }.toIntOrNull() ?: 0 }
        val cParts = current.trim().removePrefix("v").removePrefix("V").split(".")
            .map { it.filter { ch -> ch.isDigit() }.toIntOrNull() ?: 0 }
        val maxLen = maxOf(rParts.size, cParts.size)
        for (i in 0 until maxLen) {
            val r = rParts.getOrElse(i) { 0 }
            val c = cParts.getOrElse(i) { 0 }
            if (r > c) return true
            if (r < c) return false
        }
        return false
    }

    private fun performUpdateCheck() {
        val repo = getSavedRepo()
        if (repo.isBlank() || !repo.contains("/")) {
            notifyWebUpdate("NEED_REPO", "GitHub depo adı ayarlanmamış.")
            return
        }

        notifyWebUpdate("CHECKING", "GitHub üzerinden son sürüm kontrol ediliyor...")

        Thread {
            try {
                val apiUrl = URL("https://api.github.com/repos/$repo/releases/latest")
                val conn = (apiUrl.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("User-Agent", "illusion-android-updater")
                    connectTimeout = 15000
                    readTimeout = 15000
                }

                val code = conn.responseCode
                if (code == 404) {
                    notifyWebUpdate("ERROR", "Henüz yayınlanmış bir sürüm bulunamadı veya depo gizli (Private).")
                    return@Thread
                }
                if (code !in 200..299) {
                    notifyWebUpdate("ERROR", "Sunucu yanıt vermedi (Hata kodu: $code).")
                    return@Thread
                }

                val body = conn.inputStream.bufferedReader().use { it.readText() }
                conn.disconnect()

                val json = JSONObject(body)
                val tagName = json.optString("tag_name", "").removePrefix("v").removePrefix("V")
                val currentVer = getCurrentVersionName()

                if (tagName.isBlank()) {
                    notifyWebUpdate("ERROR", "Sürüm etiketi okunamadı.")
                    return@Thread
                }

                if (!isNewerVersion(tagName, currentVer)) {
                    notifyWebUpdate("UP_TO_DATE", "Yeni sürüm yok. Uygulama güncel (v$currentVer).")
                    return@Thread
                }

                val assets = json.optJSONArray("assets")
                var apkDownloadUrl: String? = null
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val asset = assets.getJSONObject(i)
                        val name = asset.optString("name", "")
                        if (name.endsWith(".apk", ignoreCase = true)) {
                            apkDownloadUrl = asset.optString("browser_download_url", "")
                            break
                        }
                    }
                }

                if (apkDownloadUrl.isNullOrBlank()) {
                    notifyWebUpdate("ERROR", "Yeni sürüm (v$tagName) bulundu ancak APK dosyası eklenmemiş.")
                    return@Thread
                }

                downloadAndInstallApk(apkDownloadUrl, tagName)

            } catch (e: Exception) {
                notifyWebUpdate("ERROR", "Bağlantı hatası: ${e.localizedMessage ?: "İnternet bağlantısını kontrol edin."}")
            }
        }.start()
    }

    private fun downloadAndInstallApk(downloadUrl: String, versionTag: String) {
        try {
            notifyWebUpdate("DOWNLOADING", "Yeni sürüm (v$versionTag) indiriliyor...", 0)

            var currentUrl = URL(downloadUrl)
            var conn: HttpURLConnection
            var redirects = 0
            while (true) {
                conn = (currentUrl.openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = false
                    setRequestProperty("User-Agent", "illusion-android-updater")
                    connectTimeout = 20000
                    readTimeout = 30000
                }
                val status = conn.responseCode
                if (status in 301..308) {
                    val location = conn.getHeaderField("Location")
                    conn.disconnect()
                    if (location.isNullOrBlank() || redirects++ > 5) {
                        throw Exception("Yönlendirme hatası")
                    }
                    currentUrl = URL(currentUrl, location)
                } else {
                    break
                }
            }

            if (conn.responseCode !in 200..299) {
                throw Exception("İndirme başarısız (HTTP ${conn.responseCode})")
            }

            val totalBytes = conn.contentLengthLong
            val updatesDir = File(cacheDir, "updates").apply { mkdirs() }
            val apkFile = File(updatesDir, "illusion-v$versionTag.apk")
            if (apkFile.exists()) apkFile.delete()

            BufferedInputStream(conn.inputStream).use { input ->
                FileOutputStream(apkFile).use { output ->
                    val buffer = ByteArray(8192)
                    var downloaded: Long = 0
                    var lastPercent = -1
                    var read: Int
                    while (input.read(buffer).also { read = it } != -1) {
                        output.write(buffer, 0, read)
                        downloaded += read
                        if (totalBytes > 0) {
                            val pct = ((downloaded * 100) / totalBytes).toInt().coerceIn(0, 100)
                            if (pct != lastPercent) {
                                lastPercent = pct
                                notifyWebUpdate("DOWNLOADING", "Yeni sürüm (v$versionTag) indiriliyor... %$pct", pct)
                            }
                        }
                    }
                    output.flush()
                }
            }
            conn.disconnect()

            runOnUiThread {
                triggerInstallWithPermissionCheck(apkFile)
            }
        } catch (e: Exception) {
            notifyWebUpdate("ERROR", "İndirme hatası: ${e.localizedMessage ?: "Tekrar deneyin."}")
        }
    }

    private fun triggerInstallWithPermissionCheck(apkFile: File) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !packageManager.canRequestPackageInstalls()) {
            pendingApkFile = apkFile
            notifyWebUpdate(
                "INSTALLING",
                "Açılan ekranda 'Bu kaynaktan izin ver' seçeneğini açıp geri dönün, kurulum başlayacak."
            )
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
        } else {
            installApkFile(apkFile)
        }
    }

    private fun installApkFile(apkFile: File) {
        try {
            notifyWebUpdate("INSTALLING", "Kurulum ekranı açılıyor... 'Güncelle'ye dokunun.")
            val apkUri = FileProvider.getUriForFile(
                this,
                "${applicationContext.packageName}.fileprovider",
                apkFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(apkUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
        } catch (e: Exception) {
            notifyWebUpdate("ERROR", "Kurulum başlatılamadı: ${e.localizedMessage}")
        }
    }

    inner class AppBridge {
        @JavascriptInterface
        fun getAppVersion(): String = getCurrentVersionName()

        @JavascriptInterface
        fun getGitHubRepo(): String = getSavedRepo()

        @JavascriptInterface
        fun setGitHubRepo(repo: String) = saveRepo(repo)

        @JavascriptInterface
        fun checkForUpdates() = performUpdateCheck()
    }
}
