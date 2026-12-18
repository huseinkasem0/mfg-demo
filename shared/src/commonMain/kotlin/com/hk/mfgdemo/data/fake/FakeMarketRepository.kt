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
            quote("XAUUSD", QuoteKind.Gold, 400_000, 1_250, 2),
            quote("US100", QuoteKind.Nasdaq, 250_000, -840, 1),
            quote("EURUSD", QuoteKind.Euro, 115_000, 120, 5),
            quote("BTCUSD", QuoteKind.Bitcoin, 9_000_000, -45_000, 2),
        )
        while (true) {
            emit(current)
            delay(1_500)
            current = current.map { quote ->
                val largest = quote.price / 10_000
                val step = random.nextLong(-largest, largest + 1)
                val price = quote.price + step
                quote.copy(price = price, change = quote.change + step, recent = quote.recent.drop(1) + price)
            }
        }
    }

    /** Invents a path that ends at [price] after moving by [change]. */
    private fun quote(symbol: String, kind: QuoteKind, price: Long, change: Long, decimals: Int): Quote {
        val size = if (change < 0) -change else change
        val recent = List(RECENT_COUNT) { index ->
            val start = price - change
            val wobble = if (index == RECENT_COUNT - 1) 0 else random.nextLong(-size / 4, size / 4 + 1)
            start + change * index / (RECENT_COUNT - 1) + wobble
        }
        return Quote(symbol, kind, price, change, decimals, recent)
    }

    private companion object {
        const val RECENT_COUNT = 24
    }
}
