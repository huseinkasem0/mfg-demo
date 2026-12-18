package com.hk.mfgdemo.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.hk.mfgdemo.AppContainer
import com.hk.mfgdemo.localization.AppLanguage
import com.hk.mfgdemo.ui.cash.FormKind
import com.hk.mfgdemo.ui.cash.MoneyFormScreen
import com.hk.mfgdemo.ui.history.HistoryScreen
import com.hk.mfgdemo.ui.home.HomeActions
import com.hk.mfgdemo.ui.home.HomeScreen
import com.hk.mfgdemo.ui.market.MarketScreen
import com.hk.mfgdemo.ui.notice.NoticeScreen
import com.hk.mfgdemo.ui.settings.SettingsScreen
import com.hk.mfgdemo.ui.theme.Look

private const val NOTICE_ROUTE = "notice"

private val FormKind.route: String
    get() = when (this) {
        FormKind.Deposit -> "cash/in"
        FormKind.Withdraw -> "cash/out"
        FormKind.Internal -> "transfer/internal"
        FormKind.Client -> "transfer/client"
    }

private fun String?.isForm(): Boolean = Tab.entries.none { it.route == this }

@Composable
fun AppNavHost(
    navController: NavHostController,
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onLookChange: (Look) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accounts by AppContainer.accounts.state.collectAsStateWithLifecycle()
    val openForm: (FormKind) -> Unit = { kind ->
        navController.navigate(kind.route) { launchSingleTop = true }
    }

    val side = if (language.layoutDirection == LayoutDirection.Rtl) -1 else 1

    NavHost(
        navController = navController,
        startDestination = Tab.Home.route,
        modifier = modifier,
        // Main pages fade. Forms also slide in from the side the language reads towards.
        enterTransition = {
            fadeIn(tween(220)) + if (targetState.destination.route.isForm()) slideInHorizontally(tween(260)) { it / 8 * side } else EnterTransition.None
        },
        exitTransition = { fadeOut(tween(120)) },
        popEnterTransition = { fadeIn(tween(220)) },
        popExitTransition = {
            fadeOut(tween(160)) + if (initialState.destination.route.isForm()) slideOutHorizontally(tween(220)) { it / 8 * side } else ExitTransition.None
        },
    ) {
        composable(Tab.Home.route) {
            HomeScreen(
                accounts = accounts,
                actions = HomeActions(
                    deposit = { openForm(FormKind.Deposit) },
                    withdraw = { openForm(FormKind.Withdraw) },
                    moveMoney = { openForm(FormKind.Internal) },
                    openHistory = { navController.openTab(Tab.History) },
                    payClient = { openForm(FormKind.Client) },
                    writeNotice = { navController.navigate(NOTICE_ROUTE) { launchSingleTop = true } },
                ),
            )
        }
        composable(Tab.Market.route) { MarketScreen() }
        composable(Tab.History.route) { HistoryScreen(accounts) }
        composable(Tab.Settings.route) {
            SettingsScreen(language, onLanguageChange, onLookChange, AppContainer::resetDemo, onSignOut)
        }
        composable(NOTICE_ROUTE) {
            NoticeScreen(
                clientCount = AppContainer.accounts.clients.size,
                onBack = { navController.popBackStack(Tab.Home.route, inclusive = false) },
            )
        }

        FormKind.entries.forEach { kind ->
            composable(kind.route) {
                MoneyFormScreen(
                    kind = kind,
                    onBack = { navController.popBackStack(Tab.Home.route, inclusive = false) },
                    onSwitchKind = { next ->
                        navController.navigate(next.route) {
                            popUpTo(kind.route) { inclusive = true }
                        }
                    },
                    onOpenHistory = {
                        // Drop the finished form first, so Back does not return to it.
                        navController.popBackStack(Tab.Home.route, inclusive = false)
                        navController.openTab(Tab.History)
                    },
                )
            }
        }
    }
}
