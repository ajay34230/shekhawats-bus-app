package com.shekhawat.busfleet.domain

import java.time.LocalDate
import java.util.Locale

enum class LedgerPeriod(val key: String, val label: String) {
    TODAY("today", "Today"),
    THIS_MONTH("month", "This month"),
    ALL_TIME("all", "All time"),

    companion object {
        fun fromKey(key: String): LedgerPeriod = entries.firstOrNull { it.key == key } ?: ALL_TIME
    }
}

fun filterFinancialEntries(
    entries: List<LocalEntry>,
    period: LedgerPeriod,
    query: String,
    today: LocalDate,
): List<LocalEntry> {
    val normalizedQuery = query.trim().lowercase(Locale.ROOT)
    val monthPrefix = "%04d-%02d".format(Locale.ROOT, today.year, today.monthValue)
    return entries.filter { entry ->
        val isFinancial = entry.moduleKey in setOf("income", "expense", "adjustment")
        val date = entry.fields["date"].orEmpty()
        val inPeriod = when (period) {
            LedgerPeriod.TODAY -> date == today.toString()
            LedgerPeriod.THIS_MONTH -> date.startsWith(monthPrefix)
            LedgerPeriod.ALL_TIME -> true
        }
        val searchable = (entry.fields.values + entry.moduleKey).joinToString(" ").lowercase(Locale.ROOT)
        isFinancial && inPeriod && (normalizedQuery.isEmpty() || searchable.contains(normalizedQuery))
    }
}
