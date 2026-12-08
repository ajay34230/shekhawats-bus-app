package com.shekhawat.busfleet.domain

data class LocalEntry(
    val id: String,
    val moduleKey: String,
    val fields: Map<String, String>,
    val createdAtMillis: Long,
    val amountPaise: Long? = null,
    val reversalOf: String? = null,
)

data class LedgerTotals(
    val incomePaise: Long,
    val expensePaise: Long,
) {
    val netPaise: Long get() = incomePaise - expensePaise
}

fun ledgerTotals(entries: List<LocalEntry>, date: String? = null): LedgerTotals {
    val selected = entries.filter { entry ->
        entry.moduleKey in setOf("income", "expense", "adjustment") &&
            entry.amountPaise != null && (date == null || entry.fields["date"] == date)
    }
    val income = selected.asSequence()
        .filter { it.moduleKey == "income" || (it.moduleKey == "adjustment" && it.fields["adjustmentType"] == "income") }
        .mapNotNull { it.amountPaise }.sumSafely()
    val expenseSigned = selected.asSequence()
        .filter { it.moduleKey == "expense" || (it.moduleKey == "adjustment" && it.fields["adjustmentType"] == "expense") }
        .mapNotNull { it.amountPaise }.sumSafely()
    val expense = if (expenseSigned == Long.MIN_VALUE) Long.MAX_VALUE else -expenseSigned
    return LedgerTotals(income, expense)
}

private fun Sequence<Long>.sumSafely(): Long = fold(0L) { total, value ->
    try {
        Math.addExact(total, value)
    } catch (_: ArithmeticException) {
        if (value >= 0) Long.MAX_VALUE else Long.MIN_VALUE
    }
}
