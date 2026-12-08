package com.shekhawat.busfleet.domain

import java.math.BigDecimal
import java.math.RoundingMode

object Money {
    /** Parses rupees without floating point; accepts up to two decimal places. */
    fun parseRupeesToPaise(value: String): Long? {
        val normalized = value.trim()
        if (!normalized.matches(Regex("[0-9]{1,9}(\\.[0-9]{1,2})?"))) return null
        return runCatching {
            BigDecimal(normalized).setScale(2, RoundingMode.UNNECESSARY)
                .movePointRight(2).longValueExact()
        }.getOrNull()
    }

    fun formatPaise(value: Long): String = BigDecimal.valueOf(value, 2).toPlainString()
}
