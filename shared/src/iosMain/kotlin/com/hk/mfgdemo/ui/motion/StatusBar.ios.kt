package com.hk.mfgdemo.ui.motion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import platform.UIKit.UIApplication
import platform.UIKit.UIStatusBarStyleDarkContent
import platform.UIKit.UIStatusBarStyleLightContent
import platform.UIKit.setStatusBarStyle

// Needs UIViewControllerBasedStatusBarAppearance = NO in Info.plist.
@Composable
actual fun StatusBarIcons(dark: Boolean) {
    SideEffect {
        UIApplication.sharedApplication.setStatusBarStyle(
            if (dark) UIStatusBarStyleDarkContent else UIStatusBarStyleLightContent,
            animated = true,
        )
    }
}
