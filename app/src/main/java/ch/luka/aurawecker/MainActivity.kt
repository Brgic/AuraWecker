package ch.luka.aurawecker

import android.annotation.SuppressLint
import android.app.Activity
import android.app.NotificationManager
import android.content.Context
import android.media.AudioManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.WindowManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient

/**
 * Vollbild-Hülle: zeigt die Oberfläche aus assets/index.html.
 * Die ganze Logik (Uhr, Wecker, Musik, Home-Assistant-Verbindung) liegt im HTML/JS,
 * hier wird nur der Bildschirm wach gehalten und die Helligkeit gesteuert.
 */
class MainActivity : Activity() {

    private lateinit var web: WebView
    private val main = Handler(Looper.getMainLooper())

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        // Auch den Bereich neben der Kamera-Aussparung nutzen (z. B. Pixel), sonst bleibt ein schwarzer Rand
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R)
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                else WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        window.decorView.setBackgroundColor(Color.BLACK)

        web = WebView(this)
        web.setBackgroundColor(Color.BLACK)
        with(web.settings) {
            javaScriptEnabled = true
            domStorageEnabled = true            // Einstellungen (URL, Token) bleiben im localStorage
            mediaPlaybackRequiresUserGesture = false
            allowFileAccess = true
            loadWithOverviewMode = true
            useWideViewPort = true
            builtInZoomControls = false
            displayZoomControls = false
        }
        web.overScrollMode = View.OVER_SCROLL_NEVER
        web.webViewClient = WebViewClient()
        web.webChromeClient = WebChromeClient()
        web.addJavascriptInterface(Bridge(), "Android")
        setContentView(web)
        hideSystemUi()

        web.loadUrl("file:///android_asset/index.html")
    }

    override fun onResume() {
        super.onResume()
        silencePanel()
        hideSystemUi()
        web.onResume()
    }

    override fun onPause() {
        web.onPause()
        super.onPause()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemUi()
    }

    /**
     * Macht alle Töne des Panels stumm (Wecker und Musik laufen über die Lautsprecher in HA).
     * System-, Klingel- und Benachrichtigungston lassen sich nur mit der Berechtigung für
     * „Nicht stören“ auf 0 setzen; das Update-Skript erteilt sie per ADB
     * (cmd notification allow_dnd ch.luka.aurawecker).
     */
    private fun silencePanel() {
        try {
            val am = getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val dnd = nm.isNotificationPolicyAccessGranted
            val streams = mutableListOf(
                AudioManager.STREAM_MUSIC, AudioManager.STREAM_ALARM, AudioManager.STREAM_DTMF
            )
            if (dnd) {
                streams += listOf(AudioManager.STREAM_SYSTEM, AudioManager.STREAM_RING, AudioManager.STREAM_NOTIFICATION)
                try { am.ringerMode = AudioManager.RINGER_MODE_SILENT } catch (e: Exception) {}
            }
            for (s in streams) {
                try { am.setStreamVolume(s, 0, 0) } catch (e: Exception) {}
            }
        } catch (e: Exception) {}
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        // Zurück-Taste schliesst nur offene Ansichten in der App, beendet sie aber nicht
        web.evaluateJavascript("window.onAndroidBack && window.onAndroidBack()", null)
    }

    @Suppress("DEPRECATION")
    @Suppress("DEPRECATION")
    private fun hideSystemUi() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // Neuere Android-Versionen: echter Vollbildmodus ohne Status- und Navigationsleiste
            window.setDecorFitsSystemWindows(false)
            window.insetsController?.let {
                it.hide(android.view.WindowInsets.Type.systemBars())
                it.systemBarsBehavior = android.view.WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
            return
        }
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            )
    }

    /** Wird aus JavaScript als window.Android aufgerufen. */
    inner class Bridge {
        /** Helligkeit 0.0–1.0 für dieses Fenster; negativ = Systemwert. */
        @JavascriptInterface
        fun setBrightness(value: Float) {
            main.post {
                val lp = window.attributes
                lp.screenBrightness = if (value < 0f) {
                    WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
                } else {
                    value.coerceIn(0.01f, 1f)
                }
                window.attributes = lp
            }
        }

        @JavascriptInterface
        fun version(): String {
            val v = try { packageManager.getPackageInfo(packageName, 0).versionName } catch (e: Exception) { "?" }
            return "$v (Android ${Build.VERSION.RELEASE})"
        }

        @JavascriptInterface
        fun reload() {
            main.post { web.reload() }
        }
    }
}
