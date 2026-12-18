package com.hk.mfgdemo.ui.motion

import androidx.compose.runtime.Composable

/** Picks dark or light clock and battery icons, to suit what is behind the status bar. */
@Composable
expect fun StatusBarIcons(dark: Boolean)
