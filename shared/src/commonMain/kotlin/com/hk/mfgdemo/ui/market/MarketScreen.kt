package com.hk.mfgdemo.ui.market

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hk.mfgdemo.AppContainer
import com.hk.mfgdemo.domain.model.Impact
import com.hk.mfgdemo.domain.model.MarketEvent
import com.hk.mfgdemo.domain.model.MarketEventKind
import com.hk.mfgdemo.domain.model.Quote
import com.hk.mfgdemo.domain.model.QuoteKind
import com.hk.mfgdemo.resources.Res
import com.hk.mfgdemo.resources.actual
import com.hk.mfgdemo.resources.all
import com.hk.mfgdemo.resources.event_cpi
import com.hk.mfgdemo.resources.event_current_account
import com.hk.mfgdemo.resources.event_jobless
import com.hk.mfgdemo.resources.event_retail
import com.hk.mfgdemo.resources.forecast
import com.hk.mfgdemo.resources.impact_high
import com.hk.mfgdemo.resources.impact_medium
import com.hk.mfgdemo.resources.market_invented
import com.hk.mfgdemo.resources.market_news
import com.hk.mfgdemo.resources.market_prices
import com.hk.mfgdemo.resources.nav_market
import com.hk.mfgdemo.resources.not_released
import com.hk.mfgdemo.resources.previous
import com.hk.mfgdemo.resources.quote_bitcoin
import com.hk.mfgdemo.resources.quote_euro
import com.hk.mfgdemo.resources.quote_gold
import com.hk.mfgdemo.resources.quote_nasdaq
import com.hk.mfgdemo.ui.components.FilterChips
import com.hk.mfgdemo.ui.components.ImpactMeter
import com.hk.mfgdemo.ui.components.PageScaffold
import com.hk.mfgdemo.ui.components.SegmentedChoice
import com.hk.mfgdemo.ui.components.Sparkline
import com.hk.mfgdemo.ui.components.surface
import com.hk.mfgdemo.ui.format.formatScaled
import com.hk.mfgdemo.ui.format.leftToRight
import com.hk.mfgdemo.ui.theme.MfgColors
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private enum class MarketTab { News, Prices }

@Composable
fun MarketScreen() {
    var tabName by rememberSaveable { mutableStateOf(MarketTab.News.name) }
    val tab = MarketTab.valueOf(tabName)

    PageScaffold(title = stringResource(Res.string.nav_market)) {
        SegmentedChoice(
            options = MarketTab.entries,
            selected = tab,
            label = {
                when (it) {
                    MarketTab.News -> stringResource(Res.string.market_news)
                    MarketTab.Prices -> stringResource(Res.string.market_prices)
                }
            },
            onSelect = { tabName = it.name },
            fillWidth = true,
        )
        Text(
            text = stringResource(Res.string.market_invented),
            style = MaterialTheme.typography.labelMedium,
            color = MfgColors.Pending,
        )
        when (tab) {
            MarketTab.News -> News()
            MarketTab.Prices -> Prices()
        }
    }
}

@Composable
private fun News() {
    var impactName by rememberSaveable { mutableStateOf("") }
    val impact = Impact.entries.firstOrNull { it.name == impactName }

    FilterChips(
        options = listOf<Impact?>(null) + Impact.entries,
        selected = impact,
        label = { if (it == null) stringResource(Res.string.all) else it.label() },
        onSelect = { impactName = it?.name.orEmpty() },
    )
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        AppContainer.market.events.filter { impact == null || it.impact == impact }.forEach { EventRow(it) }
    }
}

@Composable
private fun EventRow(event: MarketEvent) {
    Row(
        modifier = Modifier.fillMaxWidth().surface().padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column {
            Text(event.time.leftToRight(), style = MaterialTheme.typography.titleMedium, color = MfgColors.Text)
            Text(event.currency, style = MaterialTheme.typography.labelMedium, color = MfgColors.TextMuted)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Column {
                Text(stringResource(event.kind.title()), style = MaterialTheme.typography.labelLarge, color = MfgColors.Text)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    val color = if (event.impact == Impact.High) MfgColors.Error else MfgColors.Yellow
                    ImpactMeter(filled = if (event.impact == Impact.High) 3 else 2, color = color)
                    Text(event.impact.label(), style = MaterialTheme.typography.labelMedium, color = color)
                }
            }
            Row(Modifier.fillMaxWidth()) {
                Figure(stringResource(Res.string.previous), event.previous.leftToRight(), Modifier.weight(1f))
                Figure(stringResource(Res.string.forecast), event.forecast.leftToRight(), Modifier.weight(1f))
                Figure(
                    name = stringResource(Res.string.actual),
                    value = event.actual?.leftToRight() ?: stringResource(Res.string.not_released),
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun Figure(name: String, value: String, modifier: Modifier) {
    Column(modifier) {
        Text(name, style = MaterialTheme.typography.labelMedium, color = MfgColors.TextMuted)
        Text(value, style = MaterialTheme.typography.labelLarge, color = MfgColors.Text)
    }
}

@Composable
private fun Prices() {
    val flow = remember { AppContainer.market.quotes }
    val quotes by flow.collectAsStateWithLifecycle(emptyList())

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        quotes.forEach { QuoteRow(it) }
    }
}

@Composable
private fun QuoteRow(quote: Quote) {
    val up = quote.change >= 0
    Row(
        modifier = Modifier.fillMaxWidth().surface().heightIn(min = 84.dp).padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(quote.kind.title()), style = MaterialTheme.typography.labelLarge, color = MfgColors.Text)
            Text(quote.symbol, style = MaterialTheme.typography.labelMedium, color = MfgColors.TextMuted)
        }
        Sparkline(
            values = quote.recent,
            color = if (up) MfgColors.Profit else MfgColors.Error,
            modifier = Modifier.size(width = 84.dp, height = 40.dp),
        )
        // A fixed width keeps the little charts in one line down the page.
        Column(Modifier.widthIn(min = 92.dp), horizontalAlignment = Alignment.End) {
            Text(
                text = formatScaled(quote.price, quote.decimals).leftToRight(),
                style = MaterialTheme.typography.titleMedium,
                color = MfgColors.Text,
            )
            Text(
                text = ((if (up) "+" else "") + formatScaled(quote.change, quote.decimals)).leftToRight(),
                style = MaterialTheme.typography.labelMedium,
                color = if (up) MfgColors.Profit else MfgColors.Error,
            )
        }
    }
}

@Composable
private fun Impact.label(): String = when (this) {
    Impact.High -> stringResource(Res.string.impact_high)
    Impact.Medium -> stringResource(Res.string.impact_medium)
}

private fun MarketEventKind.title(): StringResource = when (this) {
    MarketEventKind.ConsumerPrices -> Res.string.event_cpi
    MarketEventKind.CurrentAccount -> Res.string.event_current_account
    MarketEventKind.RetailSales -> Res.string.event_retail
    MarketEventKind.JoblessClaims -> Res.string.event_jobless
}

private fun QuoteKind.title(): StringResource = when (this) {
    QuoteKind.Gold -> Res.string.quote_gold
    QuoteKind.Nasdaq -> Res.string.quote_nasdaq
    QuoteKind.Euro -> Res.string.quote_euro
    QuoteKind.Bitcoin -> Res.string.quote_bitcoin
}
