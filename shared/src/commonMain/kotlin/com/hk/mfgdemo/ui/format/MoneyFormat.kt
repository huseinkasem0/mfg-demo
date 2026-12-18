package com.hk.mfgdemo.ui.format

import com.hk.mfgdemo.domain.model.Currency
import com.hk.mfgdemo.domain.model.Money
import kotlin.math.abs

/** "$1,250.00", "45,000,000 LBP" or "0.01250000 BTC", with a leading minus when below zero. */
fun Money.format(): String {
    val (whole, fraction) = parts()
    val grouped = whole.reversed().chunked(3).joinToString(",").reversed()
    val number = if (fraction.isEmpty()) grouped else "$grouped.$fraction"
    val sign = if (minor < 0) "-" else ""
    return if (currency == Currency.USD) "$sign$$number" else "$sign$number ${currency.name}"
}

/** "4,000.00" from 400000 with two decimals. Used for prices, which have no currency sign. */
fun formatScaled(value: Long, decimals: Int): String {
    val digits = abs(value).toString().padStart(decimals + 1, '0')
    val whole = digits.dropLast(decimals).reversed().chunked(3).joinToString(",").reversed()
    val number = if (decimals == 0) whole else whole + "." + digits.takeLast(decimals)
    return if (value < 0) "-$number" else number
}

/** Keeps a number or an amount reading left to right inside Arabic text. */
fun String.leftToRight(): String = "\u2066$this\u2069"

/** "100" or "12.5", the way a person would type it. */
fun Money.toInputText(): String {
    val (whole, fraction) = parts()
    val short = fraction.trimEnd('0')
    return if (short.isEmpty()) whole else "$whole.$short"
}

private fun Money.parts(): Pair<String, String> {
    val digits = abs(minor).toString().padStart(currency.decimals + 1, '0')
    return digits.dropLast(currency.decimals) to digits.takeLast(currency.decimals)
}
