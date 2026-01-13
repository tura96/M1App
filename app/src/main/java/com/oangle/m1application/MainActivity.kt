package com.oangle.m1application

import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.browser.customtabs.CustomTabColorSchemeParams
import androidx.browser.customtabs.CustomTabsIntent

class MainActivity : ComponentActivity() {

    private val url = "https://prepaidreg.m1.com.sg/"
    private var windowManager: WindowManager? = null
    private var overlayView: TextView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val rootView = FrameLayout(this)
        rootView.setBackgroundColor(Color.parseColor("#F36951"))
        setContentView(rootView)

        // Check permission
        if (hasOverlayPermission()) {
            startApp()
        } else {
            // Request permission
            requestOverlayPermission()
        }
    }

    private fun hasOverlayPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Settings.canDrawOverlays(this)
        } else {
            true
        }
    }

    private fun requestOverlayPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Toast.makeText(this, "Please enable 'Display over other apps' permission", Toast.LENGTH_LONG).show()
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivityForResult(intent, 1001)
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1001) {
            if (hasOverlayPermission()) {
                startApp()
            } else {
                Toast.makeText(this, "Permission denied, launching without overlay", Toast.LENGTH_SHORT).show()
                launchChromeCustomTab()
            }
        }
    }

    private fun startApp() {
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        showOverlay()

        // Launch Chrome Custom Tab after delay
        window.decorView.postDelayed({
            launchChromeCustomTab()
        }, 200)
    }

    private fun showOverlay() {
        val density = resources.displayMetrics.density

        // Only cover Chrome Custom Tab toolbar (not status bar)
        // Chrome toolbar is about 56dp
        val toolbarHeight = (56 * density).toInt()

        // Get status bar height to position overlay below it
        val statusBarHeight = getStatusBarHeight()

        overlayView = TextView(this).apply {
            text = "        M1 Prepaid"
            setBackgroundColor(Color.parseColor("#F36951"))
            setTextColor(Color.WHITE)
            textSize = 18f
            gravity = Gravity.CENTER_VERTICAL
            setPadding((48 * density).toInt(), 0, 0, 0)
        }

        val layoutType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            toolbarHeight,
            layoutType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )

        params.gravity = Gravity.TOP or Gravity.START
        params.x = 0
        params.y = statusBarHeight  // Position below status bar

        try {
            windowManager?.addView(overlayView, params)
        } catch (e: Exception) {
            Toast.makeText(this, "Overlay error: ${e.message}", Toast.LENGTH_LONG).show()
            e.printStackTrace()
        }
    }

    private fun getStatusBarHeight(): Int {
        var result = 0
        val resourceId = resources.getIdentifier("status_bar_height", "dimen", "android")
        if (resourceId > 0) {
            result = resources.getDimensionPixelSize(resourceId)
        }
        return result
    }

    private fun launchChromeCustomTab() {
        try {
            val m1Color = Color.parseColor("#F36951")

            val colorSchemeParams = CustomTabColorSchemeParams.Builder()
                .setToolbarColor(m1Color)
                .setNavigationBarColor(m1Color)
                .build()

            val customTabsIntent = CustomTabsIntent.Builder()
                .setDefaultColorSchemeParams(colorSchemeParams)
                .setShowTitle(false)
                .setUrlBarHidingEnabled(true)
                .setShareState(CustomTabsIntent.SHARE_STATE_OFF)
                .build()

            customTabsIntent.launchUrl(this, Uri.parse(url))

        } catch (e: Exception) {
            try {
                val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                browserIntent.setPackage("com.android.chrome")
                startActivity(browserIntent)
            } catch (e2: Exception) {
                Toast.makeText(this, "Cannot open Chrome", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (overlayView != null) {
            try {
                windowManager?.removeView(overlayView)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            overlayView = null
        }
    }
}
