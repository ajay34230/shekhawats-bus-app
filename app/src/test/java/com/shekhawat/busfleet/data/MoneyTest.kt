package com.shekhawat.busfleet.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class MoneyTest {
    @Test fun convertsRupeesToIntegerPaiseExactly() {
        assertEquals(0L, Money.rupeesToPaise("0"))
        assertEquals(125L, Money.rupeesToPaise("1.25"))
        assertEquals(120L, Money.rupeesToPaise("1.2"))
        assertEquals("₹123.45", Money.formatPaise(12_345))
    }

    @Test fun rejectsFractionsBelowOnePaise() {
        assertThrows(ArithmeticException::class.java) { Money.rupeesToPaise("1.001") }
    }

    @Test fun rejectsNegativeMoney() {
        assertThrows(IllegalArgumentException::class.java) { Money.rupeesToPaise("-0.01") }
    }

    @Test fun rejectsOverflowInsteadOfWrapping() {
        assertThrows(ArithmeticException::class.java) { Money.rupeesToPaise("999999999999999999999999999") }
    }
}
