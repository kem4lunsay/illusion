package com.illusion.app

import android.annotation.SuppressLint
import android.app.Activity
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient

class MainActivity : Activity() {
    private lateinit var webView: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.parseColor("#08090d")

        webView = WebView(this)
        setContentView(webView)

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = true
        }

        webView.addJavascriptInterface(AndroidBridge(), "AndroidBridge")

        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val url = request?.url?.toString() ?: return false
                if (url.endsWith(".apk") || url.contains("/releases/")) {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    return true
                }
                return false
            }
        }

        webView.setDownloadListener { url, _, _, _, _ ->
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }

        webView.webChromeClient = WebChromeClient()
        webView.loadUrl("file:///android_asset/index.html")
    }

    override fun onBackPressed() {
        if (this::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    inner class AndroidBridge {
        @JavascriptInterface
        fun setStatusBarColor(hexColor: String) {
            runOnUiThread {
                try {
                    window.statusBarColor = Color.parseColor(hexColor)
                } catch (_: Exception) {}
            }
        }

        @JavascriptInterface
        fun downloadAndInstallUpdate(apkUrl: String, version: String) {
            runOnUiThread {
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !packageManager.canRequestPackageInstalls()) {
                        val permIntent = Intent(
                            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                            Uri.parse("package:$packageName")
                        )
                        startActivity(permIntent)
                        webView.evaluateJavascript(
                            "window.onUpdateStatus('Bilinmeyen kaynaklardan kurulum izni verip tekrar dokunun.', true)",
                            null
                        )
                        return@runOnUiThread
                    }

                    val fileName = "illusion-v$version.apk"
                    val request = DownloadManager.Request(Uri.parse(apkUrl))
                        .setTitle("Illusion v$version")
                        .setDescription("Güncelleme indiriliyor...")
                        .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                        .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
                        .setMimeType("application/vnd.android.package-archive")

                    val dm = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                    val downloadId = dm.enqueue(request)
                    val handler = Handler(Looper.getMainLooper())

                    val checker = object : Runnable {
                        override fun run() {
                            val query = DownloadManager.Query().setFilterById(downloadId)
                            val cursor = dm.query(query)
                            if (cursor != null && cursor.moveToFirst()) {
                                val statusIdx = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS)
                                val downIdx = cursor.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
                                val totalIdx = cursor.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
                                val status = cursor.getInt(statusIdx)
                                val downloaded = cursor.getLong(downIdx)
                                val total = cursor.getLong(totalIdx)
                                cursor.close()

                                if (total > 0) {
                                    val pct = ((downloaded * 100L) / total).toInt()
                                    webView.evaluateJavascript("window.onUpdateProgress($pct)", null)
                                }

                                when (status) {
                                    DownloadManager.STATUS_SUCCESSFUL -> {
                                        webView.evaluateJavascript("window.onUpdateComplete()", null)
                                        val apkUri = dm.getUriForDownloadedFile(downloadId)
                                        if (apkUri != null) {
                                            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                                                setDataAndType(apkUri, "application/vnd.android.package-archive")
                                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                            }
                                            startActivity(installIntent)
                                        }
                                    }
                                    DownloadManager.STATUS_FAILED -> {
                                        webView.evaluateJavascript(
                                            "window.onUpdateStatus('İndirme başarısız oldu.', true)",
                                            null
                                        )
                                    }
                                    else -> handler.postDelayed(this, 350)
                                }
                            } else {
                                cursor?.close()
                                handler.postDelayed(this, 350)
                            }
                        }
                    }
                    handler.post(checker)
                } catch (e: Exception) {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(apkUrl)))
                }
            }
        }
    }
}
