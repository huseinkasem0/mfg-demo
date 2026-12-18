package com.hk.mfgdemo.localization

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

enum class AppLanguage(val tag: String, val layoutDirection: LayoutDirection) {
    Arabic("ar", LayoutDirection.Rtl),
    English("en", LayoutDirection.Ltr);

    companion object {
        fun fromTag(tag: String): AppLanguage = entries.firstOrNull { it.tag == tag } ?: Arabic
    }
}

/** Sets the language that string resources are read in. Each platform does this its own way. */
expect object LocalAppLocale {
    val current: String @Composable get

    @Composable
    fun Provider(value: String?, content: @Composable () -> Unit)
}

/** Applies the chosen language and its reading direction to everything inside. */
@Composable
fun AppLanguageProvider(language: AppLanguage, content: @Composable () -> Unit) {
    LocalAppLocale.Provider(language.tag) {
        CompositionLocalProvider(
            LocalLayoutDirection provides language.layoutDirection,
            content = content,
        )
    }
}
