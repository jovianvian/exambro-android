package com.sph.exambrowser.core.security

import android.view.Window
import android.view.WindowManager
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

object ExamModeWindowHelper {
    // Keep all exam-mode window policies centralized here so it can be extended
    // later with lock task mode / dedicated device policy hooks.
    fun applyExamMode(window: Window, enabled: Boolean) {
        val insetsController = WindowInsetsControllerCompat(window, window.decorView)
        if (enabled) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
            WindowCompat.setDecorFitsSystemWindows(window, false)
            insetsController.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            insetsController.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
            WindowCompat.setDecorFitsSystemWindows(window, false)
            insetsController.show(WindowInsetsCompat.Type.systemBars())
        }
    }
}
