package com.shekhawat.busfleet.data

import java.math.BigDecimal
import java.math.RoundingMode
import java.math.BigInteger

/** Strict rupee input conversion. No binary floating point is used for money. */
internal object Money {
    fun rupeesToPaise(value: String): Long {
        val amount = BigDecimal(value.trim()).setScale(2, RoundingMode.UNNECESSARY)
        require(amount.signum() >= 0) { "Amount cannot be negative." }
        return amount.movePointRight(2).longValueExact()
    }

    fun formatPaise(paise: Long): String {
        val absolute = BigInteger.valueOf(paise).abs()
        val parts = absolute.divideAndRemainder(BigInteger.valueOf(100))
        val sign = if (paise < 0) "−" else ""
        return "$sign₹${parts[0]}.${parts[1].toString().padStart(2, '0')}"
    }
}
