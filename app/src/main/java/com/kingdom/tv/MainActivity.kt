package com.kingdom.tv

import android.app.Activity
import android.os.Bundle
import android.util.Log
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
    private val pressed = mutableSetOf<String>()
    private val axisState = mutableSetOf<String>()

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
            requestFocus()
        }
        setContentView(web)
        web.requestFocus()
        web.loadUrl("file:///android_asset/index.html")
    }

    private inner class GamepadBridge {
        @JavascriptInterface fun ready() { runOnUiThread { web.requestFocus() } }
        @JavascriptInterface fun ping(): String = "ok"
    }

    private fun jsString(s: String): String = "'" + s.replace("\\", "\\\\").replace("'", "\\'") + "'"

    private fun send(code: String, down: Boolean) {
        if (!::web.isInitialized) return
        val script = "if(window.tvGamepad){window.tvGamepad(${jsString(code)},${if (down) "true" else "false"});}"
        runOnUiThread { if (::web.isInitialized) web.evaluateJavascript(script, null) }
    }

    private fun mapped(keyCode: Int): String? = when (keyCode) {
        KeyEvent.KEYCODE_DPAD_LEFT -> "ArrowLeft"
        KeyEvent.KEYCODE_DPAD_RIGHT -> "ArrowRight"
        KeyEvent.KEYCODE_DPAD_UP -> "ArrowUp"
        KeyEvent.KEYCODE_DPAD_DOWN -> "ArrowDown"
        KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER,
        KeyEvent.KEYCODE_BUTTON_A, KeyEvent.KEYCODE_BUTTON_1 -> "Enter"
        KeyEvent.KEYCODE_BUTTON_B, KeyEvent.KEYCODE_BUTTON_2 -> "Escape"
        KeyEvent.KEYCODE_BUTTON_X, KeyEvent.KEYCODE_BUTTON_3 -> "KeyJ"
        KeyEvent.KEYCODE_BUTTON_Y, KeyEvent.KEYCODE_BUTTON_4 -> "KeyK"
        KeyEvent.KEYCODE_BUTTON_L1 -> "KeyQ"
        KeyEvent.KEYCODE_BUTTON_R1 -> "KeyE"
        KeyEvent.KEYCODE_BUTTON_L2 -> "Digit1"
        KeyEvent.KEYCODE_BUTTON_R2 -> "Digit2"
        KeyEvent.KEYCODE_BUTTON_START -> "KeyP"
        KeyEvent.KEYCODE_BUTTON_SELECT -> "KeyB"
        KeyEvent.KEYCODE_BUTTON_THUMBL -> "KeyB"
        else -> null
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val code = mapped(event.keyCode)
        if (code != null) {
            Log.d("KingdomPad", "key=${event.keyCode} action=${event.action} source=${event.source} -> $code")
            if (event.action == KeyEvent.ACTION_DOWN) {
                if (pressed.add(code)) send(code, true)
            } else if (event.action == KeyEvent.ACTION_UP) {
                pressed.remove(code)
                send(code, false)
            }
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    private fun updateAxis(code: String, active: Boolean) {
        val wasActive = axisState.contains(code)
        if (active && !wasActive) { axisState.add(code); send(code, true) }
        else if (!active && wasActive) { axisState.remove(code); send(code, false) }
    }

    override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean {
        val joystick = (event.source and InputDevice.SOURCE_CLASS_JOYSTICK) == InputDevice.SOURCE_CLASS_JOYSTICK
        if (event.action == MotionEvent.ACTION_MOVE && joystick) {
            val x = event.getAxisValue(MotionEvent.AXIS_X)
            val y = event.getAxisValue(MotionEvent.AXIS_Y)
            val hx = event.getAxisValue(MotionEvent.AXIS_HAT_X)
            val hy = event.getAxisValue(MotionEvent.AXIS_HAT_Y)
            updateAxis("ArrowLeft", x < -0.45f || hx < -0.5f)
            updateAxis("ArrowRight", x > 0.45f || hx > 0.5f)
            updateAxis("ArrowUp", y < -0.45f || hy < -0.5f)
            updateAxis("ArrowDown", y > 0.45f || hy > 0.5f)
            return true
        }
        return super.dispatchGenericMotionEvent(event)
    }

    override fun onPause() {
        pressed.toList().forEach { send(it, false) }
        axisState.toList().forEach { send(it, false) }
        pressed.clear(); axisState.clear()
        super.onPause()
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() { send("Escape", true); send("Escape", false) }
}
