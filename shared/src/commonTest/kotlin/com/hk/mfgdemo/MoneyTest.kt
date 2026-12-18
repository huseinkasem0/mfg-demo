package com.hk.mfgdemo

import com.hk.mfgdemo.domain.model.Currency
import com.hk.mfgdemo.domain.model.Money
import com.hk.mfgdemo.domain.model.cleanAmountInput
import com.hk.mfgdemo.domain.model.cleanPhone
import com.hk.mfgdemo.domain.model.isValidPhone
import com.hk.mfgdemo.domain.model.parseAmount
import com.hk.mfgdemo.domain.model.pressAmountKey
import com.hk.mfgdemo.domain.model.usd
import com.hk.mfgdemo.ui.format.format
import com.hk.mfgdemo.ui.format.toInputText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MoneyTest {
    private fun typed(text: String) = cleanAmountInput(text, Currency.USD)

    @Test
    fun cleansWhatPeopleType() {
        assertEquals("100", typed("100"))
        assertEquals("12.34", typed("12.349"))
        assertEquals("1234.5", typed("1,234.5"))
        assertEquals("0.5", typed(".5"))
        assertEquals("1.23", typed("1.2.3"))
        assertEquals("", typed("-abc"))
        assertEquals("123456789", typed("1234567890123"))
        assertEquals("45", cleanAmountInput("45.9", Currency.LBP))
        assertEquals("12.5", typed("12,5"))
    }

    @Test
    fun acceptsArabicDigits() = assertEquals("150.25", typed("١٥٠٫٢٥"))

    @Test
    fun parsesWithoutLosingCents() {
        assertEquals(usd(0, 29), parseAmount("0.29", Currency.USD))
        assertEquals(usd(100), parseAmount("100.", Currency.USD))
        assertEquals(usd(12, 50), parseAmount("12.5", Currency.USD))
        assertEquals(Money(1_250_000, Currency.BTC), parseAmount("0.0125", Currency.BTC))
        assertEquals(null, parseAmount("", Currency.USD))
    }

    @Test
    fun formats() {
        assertEquals("$1,250.00", usd(1250).format())
        assertEquals("$0.05", usd(0, 5).format())
        assertEquals("-$60.00", (usd(0) - usd(60)).format())
        assertEquals("45,000,000 LBP", Money(45_000_000, Currency.LBP).format())
        assertEquals("12.50", usd(12, 50).toInputText())
        assertEquals("100", usd(100).toInputText())
    }

    @Test
    fun checksPhoneNumbers() {
        assertEquals("3123456", cleanPhone("03 123 456"))
        assertEquals("70123456", cleanPhone("٧٠ ١٢٣ ٤٥٦"))
        assertTrue(isValidPhone("70123456"))
        assertFalse(isValidPhone("70123"))
    }

    @Test
    fun typesOnTheKeypad() {
        fun keys(keys: String) = keys.fold("") { text, key -> pressAmountKey(text, key, Currency.USD) }
        assertEquals("125.5", keys("125.5"))
        assertEquals("5", keys("05"))
        assertEquals("0.25", keys(".25"))
        assertEquals("1.23", keys("1..239"))
        assertEquals("12", keys("125<"))
        assertEquals("", keys("1<<"))
    }
}
