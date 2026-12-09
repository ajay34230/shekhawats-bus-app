package com.shekhawat.busfleet.domain

import java.time.LocalDate
import java.time.MonthDay
import java.util.Locale

enum class LedgerPeriod(val key: String, val label: String) {
    TODAY("today", "Today"),
    THIS_MONTH("month", "This month"),
    THIS_QUARTER("quarter", "This quarter"),
    THIS_HALF_YEAR("half_year", "This half-year"),
    THIS_YEAR("year", "This year"),
    CUSTOM_RANGE("custom", "Custom dates"),
    ALL_TIME("all", "All time");

    companion object {
        fun fromKey(key: String): LedgerPeriod = entries.firstOrNull { it.key == key } ?: ALL_TIME
    }
}

fun filterFinancialEntries(
    entries: List<LocalEntry>,
    period: LedgerPeriod,
    query: String,
    today: LocalDate,
    financialYearStart: String = "",
    customRangeStart: String = today.toString(),
    customRangeEnd: String = today.toString(),
): List<LocalEntry> {
    val normalizedQuery = query.trim().lowercase(Locale.ROOT)
    val periodRange = financialPeriodRange(period, today, financialYearStart, customRangeStart, customRangeEnd)
    return entries.filter { entry ->
        val isFinancial = entry.moduleKey in setOf("income", "expense", "adjustment")
        val date = entry.fields["date"].orEmpty()
        val entryDate = runCatching { LocalDate.parse(date) }.getOrNull()
        val inPeriod = when (period) {
            LedgerPeriod.ALL_TIME -> true
            LedgerPeriod.CUSTOM_RANGE -> periodRange?.let { range -> entryDate != null && !entryDate.isBefore(range.first) && !entryDate.isAfter(range.second) } ?: false
            else -> periodRange?.let { range -> entryDate != null && !entryDate.isBefore(range.first) && !entryDate.isAfter(range.second) } ?: false
        }
        val searchable = (entry.fields.values + entry.moduleKey).joinToString(" ").lowercase(Locale.ROOT)
        isFinancial && inPeriod && (normalizedQuery.isEmpty() || searchable.contains(normalizedQuery))
    }
}

/** Shared report boundaries; quarters and halves follow the configured financial year. */
fun financialPeriodRange(
    period: LedgerPeriod,
    today: LocalDate,
    financialYearStart: String = "",
    customRangeStart: String = today.toString(),
    customRangeEnd: String = today.toString(),
): Pair<LocalDate, LocalDate>? {
    val yearStart = currentFinancialYearStart(today, financialYearStart)
    return when (period) {
        LedgerPeriod.TODAY -> today to today
        LedgerPeriod.THIS_MONTH -> monthRange(today.year, today.monthValue)
        LedgerPeriod.THIS_QUARTER -> {
            val start = fiscalSubperiodStart(yearStart, today, 3)
            start to start.plusMonths(3).minusDays(1)
        }
        LedgerPeriod.THIS_HALF_YEAR -> {
            val start = fiscalSubperiodStart(yearStart, today, 6)
            start to start.plusMonths(6).minusDays(1)
        }
        LedgerPeriod.THIS_YEAR -> yearStart to yearStart.plusYears(1).minusDays(1)
        LedgerPeriod.CUSTOM_RANGE -> {
            val start = runCatching { LocalDate.parse(customRangeStart) }.getOrNull()
            val end = runCatching { LocalDate.parse(customRangeEnd) }.getOrNull()
            if (start == null || end == null || end.isBefore(start)) null else start to end
        }
        LedgerPeriod.ALL_TIME -> null
    }
}

private fun fiscalSubperiodStart(yearStart: LocalDate, today: LocalDate, monthCount: Int): LocalDate {
    var offsetMonths = 0L
    var start = yearStart
    while (offsetMonths + monthCount <= 12) {
        val candidate = yearStart.plusMonths(offsetMonths + monthCount)
        if (candidate.isAfter(today)) break
        offsetMonths += monthCount
        start = candidate
    }
    return start
}

private fun monthRange(year: Int, startMonth: Int, monthCount: Int = 1): Pair<LocalDate, LocalDate> {
    val start = LocalDate.of(year, startMonth, 1)
    val end = start.plusMonths(monthCount.toLong()).minusDays(1)
    return start to end
}

private fun currentFinancialYearStart(today: LocalDate, configuredStart: String): LocalDate {
    val monthDay = runCatching { MonthDay.parse("--$configuredStart") }.getOrNull() ?: MonthDay.of(1, 1)
    val currentYearStart = startOfFinancialYear(monthDay, today.year)
    return if (!today.isBefore(currentYearStart)) currentYearStart else {
        startOfFinancialYear(monthDay, today.year - 1)
    }
}

private fun startOfFinancialYear(monthDay: MonthDay, year: Int): LocalDate {
    val day = if (monthDay.isValidYear(year)) monthDay.dayOfMonth else 28
    return LocalDate.of(year, monthDay.month, day)
}
