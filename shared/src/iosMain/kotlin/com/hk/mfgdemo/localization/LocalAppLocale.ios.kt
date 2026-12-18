package com.hk.mfgdemo.localization

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import platform.Foundation.NSLocale
import platform.Foundation.NSUserDefaults
import platform.Foundation.preferredLanguages

actual object LocalAppLocale {
    private const val LANGUAGE_KEY = "AppleLanguages"
    private val LocalLanguage = staticCompositionLocalOf { NSLocale.preferredLanguages.first() as String }

    actual val current: String
        @Composable get() = LocalLanguage.current

    @Composable
    actual fun Provider(value: String?, content: @Composable () -> Unit) {
        if (value == null) {
            NSUserDefaults.standardUserDefaults.removeObjectForKey(LANGUAGE_KEY)
        } else {
            NSUserDefaults.standardUserDefaults.setObject(arrayListOf(value), LANGUAGE_KEY)
        }

        val language = NSLocale.preferredLanguages.first() as String
        CompositionLocalProvider(LocalLanguage provides language, content = content)
    }
}
