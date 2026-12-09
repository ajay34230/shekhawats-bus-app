package com.shekhawat.busfleet.domain

/** Builds a spreadsheet-friendly export of the already-filtered financial rows. */
fun financialEntriesCsv(entries: List<LocalEntry>): String = buildString {
    appendLine(listOf("Type", "Date", "Category", "Amount (INR)", "Payment method", "Bus", "Route or source", "Boarding stop", "Drop stop", "Passengers", "Vendor", "Note", "Status", "Reversal of", "Corrects entry").joinToString(",") { csvCell(it) })
    entries.forEach { entry ->
        val textCells = listOf(
            entry.moduleKey,
            entry.fields["date"].orEmpty(),
            entry.fields["category"].orEmpty(),
            entry.fields["paymentMethod"].orEmpty(),
            entry.fields["bus"].orEmpty(),
            entry.fields["route"].orEmpty(),
            entry.fields["origin"].orEmpty(),
            entry.fields["destination"].orEmpty(),
            entry.fields["passengerCount"].orEmpty(),
            entry.fields["vendor"].orEmpty(),
            entry.fields["note"].orEmpty(),
            entry.fields["status"].orEmpty(),
            entry.reversalOf.orEmpty(),
            entry.fields["correctsEntry"].orEmpty(),
        )
        val row = textCells.toMutableList().apply { add(3, entry.amountPaise?.let(Money::formatPaise).orEmpty()) }
        appendLine(row.mapIndexed { index, value -> csvCell(value, protectFormula = index != 3) }.joinToString(","))
    }
}

private fun csvCell(value: String, protectFormula: Boolean = true): String {
    val firstMeaningful = value.dropWhile(Char::isWhitespace).firstOrNull()
    val safeValue = if (protectFormula && firstMeaningful != null && firstMeaningful in setOf('=', '+', '-', '@')) "'$value" else value
    return "\"${safeValue.replace("\"", "\"\"")}\""
}
