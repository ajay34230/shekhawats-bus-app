package com.shekhawat.busfleet.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class LedgerTotalsTest {
    @Test fun totalsRecordedIncomeExpensesAndReversalsByDate() {
        val entries = listOf(
            LocalEntry("1", "income", mapOf("date" to "2026-12-08"), 1L, 10_000L),
            LocalEntry("2", "expense", mapOf("date" to "2026-12-08"), 2L, -2_500L),
            LocalEntry("3", "adjustment", mapOf("date" to "2026-12-08", "adjustmentType" to "income"), 3L, -1_000L, "1"),
            LocalEntry("4", "income", mapOf("date" to "2026-12-07"), 4L, 99_999L),
        )

        val today = ledgerTotals(entries, "2026-12-08")
        assertEquals(9_000L, today.incomePaise)
        assertEquals(2_500L, today.expensePaise)
        assertEquals(6_500L, today.netPaise)
        assertEquals(108_999L, ledgerTotals(entries).incomePaise)
    }
}
