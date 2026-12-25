package com.gidaktavuk.game

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import com.gidaktavuk.game.audio.ChickenSoundManager

class MainActivity : ComponentActivity() {

    private lateinit var webView: WebView
    private lateinit var soundManager: ChickenSoundManager
    private val prefs by lazy { getSharedPreferences("gidak_tavuk_3d_save", Context.MODE_PRIVATE) }

    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        soundManager = ChickenSoundManager(this)

        webView = WebView(this).apply {
            setLayerType(View.LAYER_TYPE_HARDWARE, null)
            webViewClient = WebViewClient()
            webChromeClient = WebChromeClient()
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                allowFileAccess = true
                allowContentAccess = true
                mediaPlaybackRequiresUserGesture = false
                cacheMode = WebSettings.LOAD_DEFAULT
            }
            addJavascriptInterface(AndroidBridge(), "AndroidBridge")
            loadUrl("file:///android_asset/index.html")
        }

        setContentView(webView)
    }

    private inner class AndroidBridge {
        @JavascriptInterface
        fun playSound(name: String) {
            soundManager.playByName(name)
        }

        @JavascriptInterface
        fun setSoundEnabled(enabled: Boolean) {
            soundManager.enabled = enabled
        }

        @JavascriptInterface
        fun vibrate(strong: Boolean) {
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator?.vibrate(
                        VibrationEffect.createOneShot(
                            if (strong) 45L else 18L,
                            if (strong) 185 else 95
                        )
                    )
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(if (strong) 45L else 18L)
                }
            }
        }

        @JavascriptInterface
        fun saveState(json: String) {
            prefs.edit().putString("state_json", json).apply()
        }

        @JavascriptInterface
        fun loadState(): String? {
            return prefs.getString("state_json", null)
        }
    }

    override fun onPause() {
        super.onPause()
        webView.onPause()
    }

    override fun onResume() {
        super.onResume()
        webView.onResume()
    }

    override fun onDestroy() {
        webView.destroy()
        soundManager.release()
        super.onDestroy()
    }
}
