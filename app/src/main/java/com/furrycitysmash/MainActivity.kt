package com.furrycitysmash

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val message = TextView(this).apply {
            text = "FURRY CITY SMASH\n\nПРОВЕРКА ЗАПУСКА ANDROID\n\nЕсли вы видите этот экран и приложение не закрывается, значит Android Activity запускается, а сбой связан с WebView или игровой страницей.\n\nТестовый экран"
            textSize = 20f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(15, 23, 42))
            gravity = Gravity.CENTER
            setPadding(32, 32, 32, 32)
        }

        setContentView(message)
    }
}
