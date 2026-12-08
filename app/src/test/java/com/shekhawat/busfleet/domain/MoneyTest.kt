package com.shekhawat.busfleet.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyTest {
    @Test fun parsesRupeesIntoIntegerPaise() {
        assertEquals(123456L, Money.parseRupeesToPaise("1234.56"))
        assertEquals(500L, Money.parseRupeesToPaise("5"))
        assertEquals(1L, Money.parseRupeesToPaise("0.01"))
    }

    @Test fun rejectsInvalidOrOverPreciseAmounts() {
        assertNull(Money.parseRupeesToPaise(""))
        assertNull(Money.parseRupeesToPaise("-5.00"))
        assertNull(Money.parseRupeesToPaise("1.001"))
        assertNull(Money.parseRupeesToPaise("1,000"))
    }

    @Test fun formatsNegativeCorrectionAmountsWithoutLosingPaise() {
        assertEquals("-12.34", Money.formatPaise(-1234L))
    }
}
