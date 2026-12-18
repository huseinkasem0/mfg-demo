package com.hk.mfgdemo

import androidx.compose.ui.window.ComposeUIViewController
import platform.UIKit.UIViewController

// Called from iosApp/iosApp/ContentView.swift.
fun MainViewController(): UIViewController = ComposeUIViewController { App() }
