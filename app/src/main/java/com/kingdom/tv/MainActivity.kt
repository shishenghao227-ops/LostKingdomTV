package com.kingdom.tv

import android.app.Activity
import android.os.Bundle
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.graphics.Color

class MainActivity : Activity() {
    private lateinit var web: WebView
    private val active = mutableSetOf<String>()
    private var axisLeft = false
    private var axisRight = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN)
        web = WebView(this).apply {
            setBackgroundColor(Color.BLACK)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = true
            settings.allowContentAccess = false
            settings.mediaPlaybackRequiresUserGesture = false
            webViewClient = WebViewClient()
            webChromeClient = WebChromeClient()
            addJavascriptInterface(GamepadBridge(), "TVPad")
            isFocusable = true
            isFocusableInTouchMode = true
        }
        setContentView(web)
        web.requestFocus()
        web.loadUrl("file:///android_asset/index.html")
    }

    private inner class GamepadBridge {
        @JavascriptInterface fun ready() { runOnUiThread { web.requestFocus() } }
    }

    private fun send(code: String, down: Boolean) {
        val js = "window.tvGamepad && window.tvGamepad(${quote(code)}, ${down});"
        web.post { web.evaluateJavascript(js, null) }
    }
    private fun quote(s: String) = "'" + s.replace("\\", "\\\\").replace("'", "\\'") + "'"

    private fun mapped(keyCode: Int): String? = when (keyCode) {
        KeyEvent.KEYCODE_DPAD_LEFT -> "ArrowLeft"
        KeyEvent.KEYCODE_DPAD_RIGHT -> "ArrowRight"
        KeyEvent.KEYCODE_DPAD_UP -> "ArrowUp"
        KeyEvent.KEYCODE_DPAD_DOWN -> "ArrowDown"
        KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER,
        KeyEvent.KEYCODE_BUTTON_A, KeyEvent.KEYCODE_BUTTON_1 -> "Enter" // OK/A: confirm; in-game jump
        KeyEvent.KEYCODE_BUTTON_B, KeyEvent.KEYCODE_BUTTON_2 -> "Escape" // B: dodge/cancel
        KeyEvent.KEYCODE_BUTTON_X, KeyEvent.KEYCODE_BUTTON_3 -> "KeyJ" // X: attack
        KeyEvent.KEYCODE_BUTTON_Y, KeyEvent.KEYCODE_BUTTON_4 -> "KeyK" // Y: guard/reflect
        KeyEvent.KEYCODE_BUTTON_L1 -> "KeyQ" // LB: potion
        KeyEvent.KEYCODE_BUTTON_R1 -> "KeyE" // RB: interact
        KeyEvent.KEYCODE_BUTTON_L2 -> "Digit1" // LT: reserved weapon slot
        KeyEvent.KEYCODE_BUTTON_R2 -> "Digit2" // RT: reserved special attack
        KeyEvent.KEYCODE_BUTTON_START -> "KeyP" // Start: pause
        KeyEvent.KEYCODE_BUTTON_SELECT, KeyEvent.KEYCODE_BACK -> "KeyB" // Back: backpack
        KeyEvent.KEYCODE_BUTTON_THUMBL -> "KeyB"
        else -> null
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val code = mapped(event.keyCode)
        if (code != null) {
            if (event.action == KeyEvent.ACTION_DOWN) {
                if (active.add(code)) send(code, true)
            } else if (event.action == KeyEvent.ACTION_UP) {
                active.remove(code); send(code, false)
            }
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean {
        if (event.isFromSource(InputDevice.SOURCE_JOYSTICK) || event.isFromSource(InputDevice.SOURCE_GAMEPAD)) {
            val x = event.getAxisValue(MotionEvent.AXIS_X)
            val hatX = event.getAxisValue(MotionEvent.AXIS_HAT_X)
            val left = x < -0.35f || hatX < -0.5f
            val right = x > 0.35f || hatX > 0.5f
            if (left != axisLeft) { axisLeft = left; send("ArrowLeft", left) }
            if (right != axisRight) { axisRight = right; send("ArrowRight", right) }
            return true
        }
        return super.dispatchGenericMotionEvent(event)
    }

    override fun onPause() { active.toList().forEach { send(it, false) }; active.clear(); super.onPause() }
    @Suppress("DEPRECATION") override fun onBackPressed() { send("Escape", true); send("Escape", false) }
}
