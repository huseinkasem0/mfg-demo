package com.hk.mfgdemo.domain.repo

import com.hk.mfgdemo.domain.model.MarketEvent
import com.hk.mfgdemo.domain.model.Quote
import kotlinx.coroutines.flow.Flow

interface MarketRepository {
    val events: List<MarketEvent>

    /** Updates only while somebody is looking. */
    val quotes: Flow<List<Quote>>
}
