package com.shekhawat.busfleet.domain

import java.time.LocalDate

/** Calculates expected drawer cash using the latest saved count as the next shift's opening point. */
fun expectedCashOnHandPaise(
    entries: List<LocalEntry>,
    configuredOpeningPaise: Long?,
    configuredOpeningDate: String,
    asOfBusinessDate: LocalDate,
): Long? {
    val configuredDate = runCatching { LocalDate.parse(configuredOpeningDate) }.getOrNull()
    val latestCount = entries.asSequence()
        .filter { it.moduleKey == "cash_settlement" && it.amountPaise != null }
        .mapNotNull { entry ->
            val date = runCatching { LocalDate.parse(entry.fields["date"].orEmpty()) }.getOrNull() ?: return@mapNotNull null
            if (date.isAfter(asOfBusinessDate) || (configuredDate != null && date.isBefore(configuredDate))) null else entry to date
        }
        .maxWithOrNull(compareBy<Pair<LocalEntry, LocalDate>> { it.second }.thenBy { it.first.createdAtMillis })
        ?.first

    val baseAmount: Long
    val cashEvents: List<LocalEntry>
    if (latestCount != null) {
        baseAmount = requireNotNull(latestCount.amountPaise)
        val checkpointDate = runCatching { LocalDate.parse(latestCount.fields["date"].orEmpty()) }.getOrNull()
            ?: return null
        cashEvents = entries.filter { entry ->
            isCashMovementAfterCheckpoint(entry, checkpointDate, latestCount.createdAtMillis, asOfBusinessDate)
        }
    } else {
        baseAmount = configuredOpeningPaise ?: return null
        val start = configuredDate ?: return null
        if (start.isAfter(asOfBusinessDate)) return null
        cashEvents = entries.filter { entry ->
            isCashLedgerEntry(entry) && entry.fields["date"].orEmpty().let { raw ->
                val date = runCatching { LocalDate.parse(raw) }.getOrNull()
                date != null && !date.isBefore(start) && !date.isAfter(asOfBusinessDate)
            }
        }
    }
    return safeAdd(baseAmount, ledgerTotals(cashEvents).netPaise)
}

private fun isCashLedgerEntry(entry: LocalEntry): Boolean =
    entry.moduleKey in setOf("income", "expense", "adjustment") && entry.fields["paymentMethod"] == "Cash"

/** A later-entered backdated row is already covered by a checkpoint on a later business date. */
fun isCashMovementAfterCheckpoint(
    entry: LocalEntry,
    checkpointDate: LocalDate,
    checkpointCreatedAtMillis: Long,
    asOfBusinessDate: LocalDate,
): Boolean {
    if (!isCashLedgerEntry(entry)) return false
    val date = runCatching { LocalDate.parse(entry.fields["date"].orEmpty()) }.getOrNull() ?: return false
    if (date.isAfter(asOfBusinessDate)) return false
    return date.isAfter(checkpointDate) || (date == checkpointDate && entry.createdAtMillis > checkpointCreatedAtMillis)
}

private fun safeAdd(left: Long, right: Long): Long = try {
    Math.addExact(left, right)
} catch (_: ArithmeticException) {
    if (right >= 0) Long.MAX_VALUE else Long.MIN_VALUE
}
