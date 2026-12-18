package com.hk.mfgdemo.ui.motion

import platform.UIKit.UIAccessibilityIsReduceMotionEnabled

actual fun prefersReducedMotion(): Boolean = UIAccessibilityIsReduceMotionEnabled()
