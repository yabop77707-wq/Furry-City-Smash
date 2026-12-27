package com.furrycitysmash

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.TextView

class MainActivity : Activity() {
    private var gameView: WebView? = null

    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                )

            val game = WebView(this)
            gameView = game
            game.setBackgroundColor(Color.rgb(15, 23, 42))
            game.settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                allowFileAccess = true
                allowContentAccess = true
                mediaPlaybackRequiresUserGesture = true
            }
            game.webChromeClient = WebChromeClient()
            game.webViewClient = object : WebViewClient() {
                override fun onReceivedError(
                    view: WebView?,
                    request: android.webkit.WebResourceRequest?,
                    error: android.webkit.WebResourceError?
                ) {
                    super.onReceivedError(view, request, error)
                }
            }
            setContentView(game)
            game.loadUrl("file:///android_asset/index.html")
        } catch (error: Throwable) {
            gameView?.destroy()
            gameView = null
            val message = TextView(this).apply {
                setTextColor(Color.WHITE)
                setBackgroundColor(Color.rgb(15, 23, 42))
                textSize = 16f
                setPadding(32, 32, 32, 32)
                text = "Не удалось запустить игровой экран. Обнови Android System WebView и попробуй снова.\n\nТехническая ошибка: ${error.javaClass.simpleName}"
            }
            setContentView(message)
        }
    }

    override fun onPause() {
        gameView?.onPause()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        gameView?.onResume()
    }

    override fun onDestroy() {
        gameView?.apply {
            stopLoading()
            loadUrl("about:blank")
            removeAllViews()
            destroy()
        }
        gameView = null
        super.onDestroy()
    }
}
