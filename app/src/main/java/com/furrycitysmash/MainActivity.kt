package com.furrycitysmash

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.View
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.TextView

class MainActivity : Activity() {
    private var gameView: WebView? = null
    private var restarting = false

    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            )
        startGame()
    }

    private fun startGame() {
        try {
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
                override fun onRenderProcessGone(
                    view: WebView,
                    detail: RenderProcessGoneDetail
                ): Boolean {
                    if (gameView === view && !restarting) {
                        restarting = true
                        view.post {
                            try {
                                view.stopLoading()
                                view.destroy()
                            } catch (_: Throwable) {
                            }
                            gameView = null
                            restarting = false
                            startGame()
                        }
                    }
                    return true
                }
            }
            setContentView(game)
            game.loadUrl("file:///android_asset/index.html")
        } catch (error: Throwable) {
            gameView?.let {
                try { it.destroy() } catch (_: Throwable) {}
            }
            gameView = null
            showError("Не удалось запустить игровой экран. Проверь обновление Android System WebView и Chrome.\n\nОшибка: ${error.javaClass.simpleName}")
        }
    }

    private fun showError(message: String) {
        val label = TextView(this).apply {
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(15, 23, 42))
            textSize = 16f
            setPadding(32, 32, 32, 32)
            text = message
        }
        setContentView(label)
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
        gameView?.let {
            try {
                it.stopLoading()
                it.loadUrl("about:blank")
                it.removeAllViews()
                it.destroy()
            } catch (_: Throwable) {
            }
        }
        gameView = null
        super.onDestroy()
    }
}
