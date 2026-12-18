package com.hk.mfgdemo.data.fake

import com.hk.mfgdemo.domain.model.Impact
import com.hk.mfgdemo.domain.model.MarketEvent
import com.hk.mfgdemo.domain.model.MarketEventKind
import com.hk.mfgdemo.domain.model.Quote
import com.hk.mfgdemo.domain.model.QuoteKind
import com.hk.mfgdemo.domain.repo.MarketRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlin.random.Random

/** Invented events and prices. The screen says so. */
class FakeMarketRepository(private val random: Random = Random.Default) : MarketRepository {

    override val events = listOf(
        MarketEvent("01:30", "JPY", MarketEventKind.ConsumerPrices, Impact.High, "2.3%", "2.4%", "2.4%"),
        MarketEvent("11:00", "EUR", MarketEventKind.CurrentAccount, Impact.Medium, "12.5B", "10.2B", null),
        MarketEvent("15:30", "USD", MarketEventKind.RetailSales, Impact.High, "0.2%", "0.3%", null),
        MarketEvent("15:30", "USD", MarketEventKind.JoblessClaims, Impact.Medium, "220K", "225K", null),
    )

    override val quotes: Flow<List<Quote>> = flow {
        var current = listOf(
            Quote("XAUUSD", QuoteKind.Gold, 400_000, 1_250, 2),
            Quote("US100", QuoteKind.Nasdaq, 250_000, -840, 1),
            Quote("EURUSD", QuoteKind.Euro, 115_000, 120, 5),
            Quote("BTCUSD", QuoteKind.Bitcoin, 9_000_000, -45_000, 2),
        )
        while (true) {
            emit(current)
            delay(1_500)
            current = current.map { quote ->
                val largest = quote.price / 10_000
                val step = random.nextLong(-largest, largest + 1)
                quote.copy(price = quote.price + step, change = quote.change + step)
            }
        }
    }
}
