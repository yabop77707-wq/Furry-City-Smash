package com.furrycitysmash

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.View
import android.webkit.ConsoleMessage
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.TextView

class MainActivity : Activity() {
    private var gameView: WebView? = null
    private var errorView: TextView? = null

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
            // Software rendering test for devices whose GPU driver crashes WebView.
            game.setLayerType(View.LAYER_TYPE_SOFTWARE, null)
            game.settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                allowFileAccess = true
                allowContentAccess = true
                mediaPlaybackRequiresUserGesture = true
            }
            game.webChromeClient = object : WebChromeClient() {
                override fun onConsoleMessage(message: ConsoleMessage): Boolean {
                    if (message.messageLevel() == ConsoleMessage.MessageLevel.ERROR) {
                        showError(
                            "Ошибка игры (JavaScript):\n${message.message()}\nСтрока: ${message.lineNumber()}"
                        )
                    }
                    return true
                }
            }
            game.webViewClient = object : WebViewClient() {
                override fun onReceivedError(
                    view: WebView,
                    request: WebResourceRequest,
                    error: android.webkit.WebResourceError
                ) {
                    if (request.isForMainFrame) {
                        showError("Не удалось загрузить игру.\nКод ошибки: ${error.errorCode}\n${error.description}")
                    }
                }

                override fun onRenderProcessGone(
                    view: WebView,
                    detail: RenderProcessGoneDetail
                ): Boolean {
                    if (gameView === view) {
                        gameView = null
                        showError(
                            "Android WebView аварийно завершился.\nПричина: ${if (detail.didCrash()) "сбой" else "система завершила процесс"}\nПроверь обновления Android System WebView и Chrome."
                        )
                        try {
                            view.destroy()
                        } catch (_: Throwable) {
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
            showError("Не удалось запустить игровой экран.\nОшибка: ${error.javaClass.simpleName}\n${error.message ?: ""}")
        }
    }

    private fun showError(message: String) {
        runOnUiThread {
            val label = errorView ?: TextView(this).apply {
                setTextColor(Color.WHITE)
                setBackgroundColor(Color.rgb(15, 23, 42))
                textSize = 16f
                setPadding(32, 32, 32, 32)
                errorView = this
            }
            label.text = message
            if (label.parent == null) setContentView(label)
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
