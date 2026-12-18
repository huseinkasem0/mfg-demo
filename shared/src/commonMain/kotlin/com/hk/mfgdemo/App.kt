package com.hk.mfgdemo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.hk.mfgdemo.localization.AppLanguage
import com.hk.mfgdemo.localization.AppLanguageProvider
import com.hk.mfgdemo.ui.login.LoginScreen
import com.hk.mfgdemo.ui.navigation.AppNavHost
import com.hk.mfgdemo.ui.navigation.BottomBar
import com.hk.mfgdemo.ui.theme.LocalLook
import com.hk.mfgdemo.ui.theme.Look
import com.hk.mfgdemo.ui.theme.MfgColors
import com.hk.mfgdemo.ui.theme.MfgTheme

@Composable
fun App() {
    var languageTag by rememberSaveable { mutableStateOf(AppLanguage.Arabic.tag) }
    // Demo only: there is no real session yet.
    var signedIn by rememberSaveable { mutableStateOf(false) }
    var lookName by rememberSaveable { mutableStateOf(Look.Day.name) }
    val language = AppLanguage.fromTag(languageTag)

    AppLanguageProvider(language) {
        MfgTheme {
            CompositionLocalProvider(LocalLook provides Look.valueOf(lookName)) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MfgColors.Background),
                ) {
                    if (signedIn) {
                        SignedInApp(
                            language = language,
                            onLanguageChange = { languageTag = it.tag },
                            onLookChange = { lookName = it.name },
                            onSignOut = { signedIn = false },
                        )
                    } else {
                        LoginScreen(onSignIn = { signedIn = true })
                    }
                }
            }
        }
    }
}

@Composable
private fun SignedInApp(
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onLookChange: (Look) -> Unit,
    onSignOut: () -> Unit,
) {
    val navController = rememberNavController()

    // Pages run under the floating bar, and fade out behind it.
    Box(Modifier.fillMaxSize()) {
        AppNavHost(
            navController = navController,
            language = language,
            onLanguageChange = onLanguageChange,
            onLookChange = onLookChange,
            onSignOut = onSignOut,
            modifier = Modifier.fillMaxSize(),
        )
        BottomBar(navController, Modifier.align(Alignment.BottomCenter))
    }
}
