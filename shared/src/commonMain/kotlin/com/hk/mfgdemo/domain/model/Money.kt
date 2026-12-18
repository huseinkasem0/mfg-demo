package com.hk.mfgdemo.domain.model

enum class Currency(val decimals: Int) {
    USD(2),
    LBP(0),
    BTC(8),
}

/** An amount in the currency's smallest unit (cents for USD). Never use Double for money. */
data class Money(val minor: Long, val currency: Currency) {
    val isPositive: Boolean get() = minor > 0

    operator fun plus(other: Money): Money {
        requireSameCurrency(other)
        return copy(minor = minor + other.minor)
    }

    operator fun minus(other: Money): Money {
        requireSameCurrency(other)
        return copy(minor = minor - other.minor)
    }

    operator fun compareTo(other: Money): Int {
        requireSameCurrency(other)
        return minor.compareTo(other.minor)
    }

    private fun requireSameCurrency(other: Money) {
        require(currency == other.currency) { "Cannot mix $currency with ${other.currency}" }
    }
}

/** "1250.00", for searching. Use format() for display. */
fun Money.plainText(): String {
    val digits = minor.toString().padStart(currency.decimals + 1, '0')
    val whole = digits.dropLast(currency.decimals)
    return if (currency.decimals == 0) whole else whole + "." + digits.takeLast(currency.decimals)
}

fun usd(dollars: Long, cents: Int = 0): Money = Money(dollars * 100 + cents, Currency.USD)

private const val MAX_WHOLE_DIGITS = 9

/**
 * Keeps what can be typed as an amount. Arabic digits are accepted.
 *
 * Some keyboards offer a comma instead of a point, so a single comma is read as the decimal mark.
 * "12,5" must never turn into 125.
 */
fun cleanAmountInput(raw: String, currency: Currency): String {
    val commaIsDecimal = '.' !in raw && raw.count { it == ',' } == 1
    val result = StringBuilder()
    var decimals = -1
    for (char in raw.toLatinDigits()) {
        when {
            char in '0'..'9' && decimals < 0 -> if (result.length < MAX_WHOLE_DIGITS) result.append(char)
            char in '0'..'9' -> if (decimals < currency.decimals) {
                result.append(char)
                decimals++
            }
            (char == '.' || char == '٫' || (char == ',' && commaIsDecimal)) && decimals < 0 -> {
                if (currency.decimals == 0) return result.toString()
                if (result.isEmpty()) result.append('0')
                result.append('.')
                decimals = 0
            }
        }
    }
    return result.toString()
}

const val DELETE_KEY = '<'

/** What the amount becomes after a key on the in-app keypad is pressed. */
fun pressAmountKey(text: String, key: Char, currency: Currency): String = when {
    key == DELETE_KEY -> text.dropLast(1)
    // "05" means nothing, so the first real digit takes the place of a lone zero.
    text == "0" && key in '0'..'9' -> key.toString()
    key == '.' && '.' in text -> text
    else -> cleanAmountInput(text + key, currency)
}

/** Reads text that came from [cleanAmountInput]. Returns null when there is no amount yet. */
fun parseAmount(text: String, currency: Currency): Money? {
    if (text.isEmpty()) return null
    val whole = text.substringBefore('.').toLongOrNull() ?: return null
    val fraction = text.substringAfter('.', "").padEnd(currency.decimals, '0')
    if (fraction.length > currency.decimals) return null
    var scale = 1L
    repeat(currency.decimals) { scale *= 10 }
    val fractionMinor = if (fraction.isEmpty()) 0L else fraction.toLongOrNull() ?: return null
    return Money(whole * scale + fractionMinor, currency)
}

fun String.toLatinDigits(): String = map { char ->
    when (char) {
        in '٠'..'٩' -> '0' + (char - '٠')
        in '۰'..'۹' -> '0' + (char - '۰')
        else -> char
    }
}.joinToString("")
