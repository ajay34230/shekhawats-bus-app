package com.shekhawat.busfleet.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class CashbookBalanceTest {
    private val closeDate = LocalDate.parse("2026-12-08")
    private val asOfDate = LocalDate.parse("2026-12-09")

    @Test
    fun backdatedCashEntryCreatedAfterCloseIsNotCountedAgain() {
        val close = cashCount(closeDate, createdAt = 100L, cashPaise = 50_000L)
        val backdatedIncome = cashEntry("income", "2026-12-07", createdAt = 200L, amountPaise = 20_000L)

        assertEquals(50_000L, expectedCashOnHandPaise(listOf(close, backdatedIncome), null, "", asOfDate))
    }

    @Test
    fun sameDayEntryRecordedAfterCloseUpdatesExpectedCash() {
        val close = cashCount(closeDate, createdAt = 100L, cashPaise = 50_000L)
        val laterIncome = cashEntry("income", "2026-12-08", createdAt = 200L, amountPaise = 5_000L)

        assertEquals(55_000L, expectedCashOnHandPaise(listOf(close, laterIncome), null, "", asOfDate))
    }

    @Test
    fun laterBusinessDayEntryUpdatesExpectedCash() {
        val close = cashCount(closeDate, createdAt = 100L, cashPaise = 50_000L)
        val nextDayExpense = cashEntry("expense", "2026-12-09", createdAt = 200L, amountPaise = -7_500L)

        assertEquals(42_500L, expectedCashOnHandPaise(listOf(close, nextDayExpense), null, "", asOfDate))
    }

    private fun cashCount(date: LocalDate, createdAt: Long, cashPaise: Long) = LocalEntry(
        id = "close-$createdAt",
        moduleKey = "cash_settlement",
        fields = mapOf("date" to date.toString(), "settlementStatus" to "CLOSED"),
        createdAtMillis = createdAt,
        amountPaise = cashPaise,
    )

    private fun cashEntry(module: String, date: String, createdAt: Long, amountPaise: Long) = LocalEntry(
        id = "$module-$createdAt",
        moduleKey = module,
        fields = mapOf("date" to date, "paymentMethod" to "Cash"),
        createdAtMillis = createdAt,
        amountPaise = amountPaise,
    )
}
