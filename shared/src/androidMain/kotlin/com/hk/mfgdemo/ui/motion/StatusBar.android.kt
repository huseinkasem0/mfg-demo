package com.hk.mfgdemo.ui.motion

import android.os.Build
import android.view.View
import android.view.WindowInsetsController
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView

@Composable
actual fun StatusBarIcons(dark: Boolean) {
    val view = LocalView.current
    SideEffect {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val flag = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
            view.windowInsetsController?.setSystemBarsAppearance(if (dark) flag else 0, flag)
        } else {
            @Suppress("DEPRECATION")
            view.systemUiVisibility = if (dark) {
                view.systemUiVisibility or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            } else {
                view.systemUiVisibility and View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv()
            }
        }
    }
}
