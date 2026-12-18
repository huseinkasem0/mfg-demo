package com.hk.mfgdemo.ui.market

import androidx.compose.runtime.Composable
import com.hk.mfgdemo.resources.Res
import com.hk.mfgdemo.resources.market_empty
import com.hk.mfgdemo.resources.nav_market
import com.hk.mfgdemo.ui.components.EmptyMessage
import com.hk.mfgdemo.ui.components.PageScaffold
import org.jetbrains.compose.resources.stringResource

@Composable
fun MarketScreen() {
    PageScaffold(title = stringResource(Res.string.nav_market)) {
        EmptyMessage(stringResource(Res.string.market_empty))
    }
}
