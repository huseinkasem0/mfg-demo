package com.hk.mfgdemo.domain.model

enum class Impact { High, Medium }

data class MarketEvent(
    val time: String,
    val currency: String,
    val kind: MarketEventKind,
    val impact: Impact,
    val previous: String,
    val forecast: String,
    /** Null until the number is really out. Never show "released" without it. */
    val actual: String?,
)

enum class MarketEventKind { ConsumerPrices, CurrentAccount, RetailSales, JoblessClaims }

/** A price kept as a whole number, with [decimals] digits after the point. */
data class Quote(val symbol: String, val kind: QuoteKind, val price: Long, val change: Long, val decimals: Int, val recent: List<Long>)

enum class QuoteKind { Gold, Nasdaq, Euro, Bitcoin }
