package com.hk.mfgdemo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.hk.mfgdemo.localization.AppLanguage
import com.hk.mfgdemo.localization.AppLanguageProvider
import com.hk.mfgdemo.ui.login.LoginScreen
import com.hk.mfgdemo.ui.navigation.AppNavHost
import com.hk.mfgdemo.ui.navigation.BottomBar
import com.hk.mfgdemo.ui.theme.MfgColors
import com.hk.mfgdemo.ui.theme.MfgTheme

@Composable
fun App() {
    var languageTag by rememberSaveable { mutableStateOf(AppLanguage.Arabic.tag) }
    // Demo only: there is no real session yet.
    var signedIn by rememberSaveable { mutableStateOf(false) }
    val language = AppLanguage.fromTag(languageTag)

    AppLanguageProvider(language) {
        MfgTheme {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MfgColors.Background)
                    .statusBarsPadding(),
            ) {
                if (signedIn) {
                    SignedInApp(
                        language = language,
                        onLanguageChange = { languageTag = it.tag },
                        onSignOut = { signedIn = false },
                    )
                } else {
                    LoginScreen(onSignIn = { signedIn = true })
                }
            }
        }
    }
}

@Composable
private fun SignedInApp(
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onSignOut: () -> Unit,
) {
    val navController = rememberNavController()

    Column(Modifier.fillMaxSize()) {
        AppNavHost(
            navController = navController,
            language = language,
            onLanguageChange = onLanguageChange,
            onSignOut = onSignOut,
            modifier = Modifier.weight(1f),
        )
        BottomBar(navController)
    }
}
