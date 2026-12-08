package com.shekhawat.busfleet.domain

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class FinancialRecordFilterTest {
    private val today = LocalDate.of(2026, 12, 8)
    private val records = listOf(
        entry("today", "income", "2026-12-08", "Route collection"),
        entry("this-month", "expense", "2026-12-02", "Fuel"),
        entry("last-month", "expense", "2026-11-30", "Repair"),
        entry("fare", "fares", "2026-12-08", "Fare row"),
    )

    @Test fun datePeriodsShowOnlyFinancialRecordsForThatPeriod() {
        assertEquals(listOf("today"), filterFinancialEntries(records, LedgerPeriod.TODAY, "", today).map(LocalEntry::id))
        assertEquals(listOf("today", "this-month"), filterFinancialEntries(records, LedgerPeriod.THIS_MONTH, "", today).map(LocalEntry::id))
        assertEquals(listOf("today", "this-month", "last-month"), filterFinancialEntries(records, LedgerPeriod.ALL_TIME, "", today).map(LocalEntry::id))
    }

    @Test fun searchChecksSavedFieldValuesWithoutChangingDateFilter() {
        val result = filterFinancialEntries(records, LedgerPeriod.THIS_MONTH, "fuel", today)

        assertEquals(listOf("this-month"), result.map(LocalEntry::id))
    }

    private fun entry(id: String, module: String, date: String, note: String) = LocalEntry(
        id = id,
        moduleKey = module,
        fields = mapOf("date" to date, "note" to note),
        createdAtMillis = 0L,
        amountPaise = if (module == "fares") null else 100L,
    )
}
