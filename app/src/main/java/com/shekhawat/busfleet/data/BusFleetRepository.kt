package com.shekhawat.busfleet.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import java.util.UUID

internal data class RouteSummary(val id: Long, val name: String, val code: String, val stops: List<String>)
internal data class StopOption(val id: Long, val name: String)
internal data class FareRow(val routeId: Long, val fromPosition: Int, val toPosition: Int, val origin: String, val destination: String, val amountPaise: Long)
internal data class TicketReceipt(
    val id: Long, val serial: String, val route: String, val origin: String, val destination: String,
    val passengers: Int, val totalPaise: Long, val paymentStatus: String, val createdAt: Long
)
internal data class DashboardTotals(val ticketCount: Int, val incomePaise: Long, val expensePaise: Long, val pendingPaise: Long)
internal data class CashbookTotals(val receivedPaise: Long, val paidPaise: Long, val settlementsPaise: Long) {
    val balancePaise: Long get() = receivedPaise - paidPaise - settlementsPaise
}
internal data class FleetBus(val id: Long, val fleetNumber: String, val registration: String, val model: String, val status: String)
internal data class Reminder(val id: Long, val title: String, val dueAt: Long, val notes: String)
internal data class FinancialRecord(val id: Long, val type: String, val sourceType: String, val note: String, val amountPaise: Long, val status: String, val occurredAt: Long)
private data class FinancialSource(val type: String, val sourceType: String, val sourceId: Long, val amountPaise: Long, val status: String)

/** All money is stored as integer paise. Sale creation and idempotency are one SQL transaction. */
internal class BusFleetRepository(context: Context) : AutoCloseable {
    private val helper = BusFleetDatabase(context.applicationContext)
    private val db: SQLiteDatabase get() = helper.writableDatabase

    fun routes(): List<RouteSummary> {
        val result = mutableListOf<RouteSummary>()
        db.rawQuery("SELECT id,name,code FROM routes WHERE active=1 ORDER BY name COLLATE NOCASE", null).use { c ->
            while (c.moveToNext()) {
                val id = c.getLong(0)
                val stops = mutableListOf<String>()
                db.rawQuery("SELECT s.name FROM route_stops rs JOIN stops s ON s.id=rs.stop_id WHERE rs.route_id=? ORDER BY rs.position", arrayOf(id.toString())).use { sc ->
                    while (sc.moveToNext()) stops += sc.getString(0)
                }
                result += RouteSummary(id, c.getString(1), c.getString(2), stops)
            }
        }
        return result
    }

    fun stops(): List<StopOption> {
        val result = mutableListOf<StopOption>()
        db.rawQuery("SELECT id,name FROM stops WHERE archived=0 ORDER BY name COLLATE NOCASE", null).use { c ->
            while (c.moveToNext()) result += StopOption(c.getLong(0), c.getString(1))
        }
        return result
    }

    fun createStop(name: String): Long {
        val clean = name.trim().take(80)
        require(clean.isNotEmpty()) { "Enter a stop name." }
        return db.insertOrThrow("stops", null, ContentValues().apply { put("name", clean) })
    }

    fun renameStop(id: Long, name: String) {
        val clean = name.trim().take(80)
        require(clean.isNotEmpty()) { "Enter a stop name." }
        val changed = db.update("stops", ContentValues().apply { put("name", clean) }, "id=? AND archived=0", arrayOf(id.toString()))
        require(changed == 1) { "Stop was not found or is archived." }
    }

    fun archiveStop(id: Long) {
        val routeUseCount = db.rawQuery("SELECT COUNT(*) FROM route_stops rs JOIN routes r ON r.id=rs.route_id WHERE rs.stop_id=? AND r.active=1", arrayOf(id.toString())).use { c -> c.moveToFirst(); c.getInt(0) }
        require(routeUseCount == 0) { "This stop belongs to an active route and cannot be archived." }
        val changed = db.update("stops", ContentValues().apply { put("archived", 1) }, "id=? AND archived=0", arrayOf(id.toString()))
        require(changed == 1) { "Stop was not found or is already archived." }
    }

    fun createRoute(name: String, code: String, stopNames: List<String>): Long {
        val cleanName = name.trim().take(80)
        val cleanCode = code.trim().uppercase().take(20)
        val cleanStops = stopNames.map { it.trim() }.filter { it.isNotEmpty() }
        require(cleanName.isNotEmpty()) { "Enter a route name." }
        require(cleanCode.isNotEmpty()) { "Enter a route code." }
        require(cleanStops.size >= 2 && cleanStops.distinctBy { it.lowercase() }.size >= 2) { "Add at least two different stops." }
        db.beginTransaction()
        try {
            val routeId = db.insertOrThrow("routes", null, ContentValues().apply {
                put("name", cleanName); put("code", cleanCode); put("created_at", System.currentTimeMillis())
            })
            cleanStops.forEachIndexed { index, stopName ->
                val stopId = db.rawQuery("SELECT id FROM stops WHERE name=? COLLATE NOCASE AND archived=0 LIMIT 1", arrayOf(stopName)).use { c ->
                    if (c.moveToFirst()) c.getLong(0) else db.insertOrThrow("stops", null, ContentValues().apply { put("name", stopName) })
                }
                db.insertOrThrow("route_stops", null, ContentValues().apply {
                    put("route_id", routeId); put("stop_id", stopId); put("position", index)
                })
            }
            db.setTransactionSuccessful()
            return routeId
        } finally { db.endTransaction() }
    }

    fun archiveRoute(routeId: Long) {
        val tickets = db.rawQuery("SELECT COUNT(*) FROM tickets WHERE route_id=?", arrayOf(routeId.toString())).use { c -> c.moveToFirst(); c.getInt(0) }
        require(tickets == 0) { "This route has ticket history. Keep it available so its records remain traceable." }
        val changed = db.update("routes", ContentValues().apply { put("active", 0) }, "id=? AND active=1", arrayOf(routeId.toString()))
        require(changed == 1) { "Route was not found or is already archived." }
    }

    fun setFare(routeId: Long, fromPosition: Int, toPosition: Int, amountPaise: Long) {
        require(amountPaise >= 0) { "Fare cannot be negative." }
        val from = stopAt(routeId, fromPosition) ?: error("Origin is not on this route.")
        val to = stopAt(routeId, toPosition) ?: error("Destination is not on this route.")
        require(fromPosition < toPosition) { "Choose a destination later in this route direction." }
        val now = System.currentTimeMillis()
        db.beginTransaction()
        try {
            db.execSQL("UPDATE fares SET active=0 WHERE route_id=? AND from_position=? AND to_position=? AND active=1", arrayOf(routeId, fromPosition, toPosition))
            db.insertOrThrow("fares", null, ContentValues().apply {
                put("route_id", routeId); put("from_stop_id", from.id); put("to_stop_id", to.id)
                put("from_position", fromPosition); put("to_position", toPosition)
                put("amount_paise", amountPaise); put("active", 1); put("effective_at", now); put("created_at", now)
            })
            db.setTransactionSuccessful()
        } finally { db.endTransaction() }
    }

    fun farePaise(routeId: Long, fromPosition: Int, toPosition: Int): Long? {
        if (fromPosition < 0 || toPosition <= fromPosition) return null
        return db.rawQuery("SELECT amount_paise FROM fares WHERE route_id=? AND from_position=? AND to_position=? AND active=1",
            arrayOf(routeId.toString(), fromPosition.toString(), toPosition.toString())).use { c -> if (c.moveToFirst()) c.getLong(0) else null }
    }

    fun activeFares(): List<FareRow> = db.rawQuery("""SELECT f.route_id,f.from_position,f.to_position,fromStop.name,toStop.name,f.amount_paise
        FROM fares f JOIN routes r ON r.id=f.route_id
        JOIN route_stops fromOccurrence ON fromOccurrence.route_id=f.route_id AND fromOccurrence.position=f.from_position
        JOIN stops fromStop ON fromStop.id=fromOccurrence.stop_id
        JOIN route_stops toOccurrence ON toOccurrence.route_id=f.route_id AND toOccurrence.position=f.to_position
        JOIN stops toStop ON toStop.id=toOccurrence.stop_id
        WHERE f.active=1 AND r.active=1 ORDER BY r.name, f.from_position, f.to_position""", null).use { c ->
        buildList { while (c.moveToNext()) add(FareRow(c.getLong(0), c.getInt(1), c.getInt(2), c.getString(3), c.getString(4), c.getLong(5))) }
    }

    fun issueTicket(routeId: Long, fromPosition: Int, toPosition: Int, passengers: Int, payment: String, idempotencyKey: String = UUID.randomUUID().toString()): TicketReceipt {
        require(passengers in 1..99) { "Passenger count must be from 1 to 99." }
        require(payment in setOf("CASH", "UPI_PENDING", "CREDIT")) { "Choose a supported payment status." }
        db.beginTransaction()
        try {
            val prior = ticketByKey(idempotencyKey)
            if (prior != null) { db.setTransactionSuccessful(); return prior }
            val from = stopAt(routeId, fromPosition) ?: error("Origin is not on this route.")
            val to = stopAt(routeId, toPosition) ?: error("Destination is not on this route.")
            require(fromPosition < toPosition) { "Destination must follow origin on this route." }
            val fare = db.rawQuery("SELECT amount_paise FROM fares WHERE route_id=? AND from_position=? AND to_position=? AND active=1", arrayOf(routeId.toString(), fromPosition.toString(), toPosition.toString())).use { c ->
                if (c.moveToFirst()) c.getLong(0) else error("No fare configured for ${from.name} to ${to.name}.")
            }
            val total = Math.multiplyExact(fare, passengers.toLong())
            val created = System.currentTimeMillis()
            val serial = "T-${UUID.randomUUID().toString().uppercase()}"
            val ticketId = db.insertOrThrow("tickets", null, ContentValues().apply {
                put("serial", serial); put("idempotency_key", idempotencyKey); put("route_id", routeId)
                put("from_stop_id", from.id); put("to_stop_id", to.id); put("from_position", fromPosition); put("to_position", toPosition); put("passenger_count", passengers)
                put("route_name_snapshot", scalarText("SELECT name FROM routes WHERE id=?", routeId)); put("from_name_snapshot", from.name); put("to_name_snapshot", to.name)
                put("unit_fare_paise", fare); put("total_paise", total); put("payment_method", payment)
                put("payment_status", if (payment == "UPI_PENDING") "PENDING" else if (payment == "CREDIT") "DUE" else "PAID"); put("created_at", created)
            })
            db.insertOrThrow("financial_records", null, ContentValues().apply {
                put("record_type", "INCOME"); put("source_type", "TICKET"); put("source_id", ticketId)
                put("amount_paise", total); put("status", if (payment == "UPI_PENDING" || payment == "CREDIT") "DUE" else "POSTED")
                put("occurred_at", created); put("created_at", created); put("note", "Ticket $serial")
            })
            if (payment == "CASH") db.insertOrThrow("cashbook_entries", null, ContentValues().apply {
                put("entry_type", "TICKET_RECEIPT"); put("source_type", "TICKET"); put("source_id", ticketId)
                put("amount_paise", total); put("direction", "IN"); put("occurred_at", created); put("created_at", created)
            })
            val routeName = scalarText("SELECT name FROM routes WHERE id=?", routeId)
            val receipt = TicketReceipt(ticketId, serial, routeName, from.name, to.name, passengers, total,
                if (payment == "UPI_PENDING") "PENDING" else if (payment == "CREDIT") "DUE" else "PAID", created)
            db.setTransactionSuccessful()
            return receipt
        } finally { db.endTransaction() }
    }

    fun recordExpense(category: String, description: String, amountPaise: Long, occurredAt: Long = System.currentTimeMillis()) {
        require(category.trim().isNotEmpty()) { "Choose an expense category." }
        require(amountPaise > 0) { "Expense must be greater than zero." }
        val created = System.currentTimeMillis()
        db.beginTransaction()
        try {
            val expenseId = db.insertOrThrow("expenses", null, ContentValues().apply {
                put("category", category.trim().take(40)); put("description", description.trim().take(240))
                put("amount_paise", amountPaise); put("occurred_at", occurredAt); put("created_at", created)
            })
            db.insertOrThrow("financial_records", null, ContentValues().apply {
                put("record_type", "EXPENSE"); put("source_type", "EXPENSE"); put("source_id", expenseId)
                put("amount_paise", amountPaise); put("status", "POSTED"); put("occurred_at", occurredAt)
                put("created_at", created); put("note", "${category.trim().take(40)}: ${description.trim().take(200)}")
            })
            db.insertOrThrow("cashbook_entries", null, ContentValues().apply {
                put("entry_type", "EXPENSE_PAYMENT"); put("source_type", "EXPENSE"); put("source_id", expenseId)
                put("amount_paise", amountPaise); put("direction", "OUT"); put("occurred_at", occurredAt); put("created_at", created)
            })
            db.setTransactionSuccessful()
        } finally { db.endTransaction() }
    }

    fun recordIncome(category: String, description: String, amountPaise: Long, occurredAt: Long = System.currentTimeMillis()) {
        require(category.trim().isNotEmpty()) { "Choose an income category." }
        require(amountPaise > 0) { "Income must be greater than zero." }
        val created = System.currentTimeMillis()
        db.beginTransaction()
        try {
            val sourceId = db.insertOrThrow("financial_records", null, ContentValues().apply {
                put("record_type", "INCOME"); put("source_type", "MANUAL_INCOME"); put("source_id", System.nanoTime())
                put("amount_paise", amountPaise); put("status", "POSTED"); put("occurred_at", occurredAt)
                put("created_at", created); put("note", "$category: ${description.trim().take(200)}")
            })
            db.insertOrThrow("cashbook_entries", null, ContentValues().apply {
                put("entry_type", "OTHER_RECEIPT"); put("source_type", "MANUAL_INCOME"); put("source_id", sourceId)
                put("amount_paise", amountPaise); put("direction", "IN"); put("occurred_at", occurredAt); put("created_at", created)
                put("note", category.trim().take(40))
            })
            db.setTransactionSuccessful()
        } finally { db.endTransaction() }
    }

    fun cashbookTotals(start: Long, end: Long): CashbookTotals {
        fun sum(sql: String): Long = db.rawQuery(sql, arrayOf(start.toString(), end.toString())).use { c -> c.moveToFirst(); c.getLong(0) }
        val received = sum("SELECT COALESCE(SUM(amount_paise),0) FROM cashbook_entries WHERE direction='IN' AND occurred_at>=? AND occurred_at<?")
        val paid = sum("SELECT COALESCE(SUM(amount_paise),0) FROM cashbook_entries WHERE direction='OUT' AND entry_type!='SETTLEMENT' AND occurred_at>=? AND occurred_at<?")
        val settlements = sum("SELECT COALESCE(SUM(amount_paise),0) FROM cashbook_entries WHERE entry_type='SETTLEMENT' AND occurred_at>=? AND occurred_at<?")
        return CashbookTotals(received, paid, settlements)
    }

    fun settleCashbook(amountPaise: Long, note: String, occurredAt: Long = System.currentTimeMillis()) {
        require(amountPaise > 0) { "Settlement amount must be greater than zero." }
        val created = System.currentTimeMillis()
        db.beginTransaction()
        try {
            val balance = db.rawQuery("SELECT COALESCE(SUM(CASE WHEN direction='IN' THEN amount_paise ELSE -amount_paise END),0) FROM cashbook_entries", null).use { c -> c.moveToFirst(); c.getLong(0) }
            require(amountPaise <= balance) { "Settlement cannot exceed the current cashbook balance." }
            db.insertOrThrow("cashbook_entries", null, ContentValues().apply {
                put("entry_type", "SETTLEMENT"); put("source_type", "SETTLEMENT"); put("source_id", System.nanoTime())
                put("amount_paise", amountPaise); put("direction", "OUT"); put("occurred_at", occurredAt)
                put("created_at", created); put("note", note.trim().take(200))
            })
            db.setTransactionSuccessful()
        } finally { db.endTransaction() }
    }

    fun addBus(fleetNumber: String, registration: String, model: String) {
        require(fleetNumber.trim().isNotEmpty() && registration.trim().isNotEmpty()) { "Fleet number and registration are required." }
        db.insertOrThrow("buses", null, ContentValues().apply {
            put("fleet_number", fleetNumber.trim().uppercase().take(30)); put("registration", registration.trim().uppercase().take(30))
            put("make_model", model.trim().take(80)); put("created_at", System.currentTimeMillis())
        })
    }

    fun updateBus(id: Long, fleetNumber: String, registration: String, model: String) {
        require(fleetNumber.trim().isNotEmpty() && registration.trim().isNotEmpty()) { "Fleet number and registration are required." }
        val changed = db.update("buses", ContentValues().apply {
            put("fleet_number", fleetNumber.trim().uppercase().take(30)); put("registration", registration.trim().uppercase().take(30)); put("make_model", model.trim().take(80))
        }, "id=?", arrayOf(id.toString()))
        require(changed == 1) { "Bus record was not found." }
    }

    fun archiveBus(id: Long) {
        val changed = db.update("buses", ContentValues().apply { put("status", "ARCHIVED") }, "id=? AND status!='ARCHIVED'", arrayOf(id.toString()))
        require(changed == 1) { "Bus record was not found or is already archived." }
    }

    fun buses(): List<FleetBus> = db.rawQuery("SELECT id,fleet_number,registration,make_model,status FROM buses ORDER BY fleet_number", null).use { c ->
        buildList { while (c.moveToNext()) add(FleetBus(c.getLong(0), c.getString(1), c.getString(2), c.getString(3), c.getString(4))) }
    }

    fun createReminder(title: String, dueAt: Long, notes: String): Long {
        require(title.trim().isNotEmpty()) { "Enter a reminder title." }
        return db.insertOrThrow("reminders", null, ContentValues().apply {
            put("title", title.trim().take(100)); put("due_at", dueAt); put("notes", notes.trim().take(300)); put("created_at", System.currentTimeMillis())
        })
    }
    fun reminders(): List<Reminder> = db.rawQuery("SELECT id,title,due_at,notes FROM reminders WHERE completed_at IS NULL AND deleted_at IS NULL ORDER BY due_at", null).use { c ->
        buildList { while (c.moveToNext()) add(Reminder(c.getLong(0), c.getString(1), c.getLong(2), c.getString(3))) }
    }
    fun completeReminder(id: Long) { db.execSQL("UPDATE reminders SET completed_at=? WHERE id=? AND completed_at IS NULL", arrayOf(System.currentTimeMillis(), id)) }
    fun updateReminder(id: Long, title: String, dueAt: Long, notes: String) {
        require(title.trim().isNotEmpty()) { "Enter a reminder title." }
        val changed = db.update("reminders", ContentValues().apply {
            put("title", title.trim().take(100)); put("due_at", dueAt); put("notes", notes.trim().take(300))
        }, "id=? AND completed_at IS NULL AND deleted_at IS NULL", arrayOf(id.toString()))
        require(changed == 1) { "Reminder was not found or is already closed." }
    }
    fun deleteReminder(id: Long) {
        val changed = db.update("reminders", ContentValues().apply { put("deleted_at", System.currentTimeMillis()) },
            "id=? AND deleted_at IS NULL", arrayOf(id.toString()))
        require(changed == 1) { "Reminder was not found or already removed." }
    }
    fun setting(key: String): String? = db.rawQuery("SELECT setting_value FROM settings WHERE setting_key=?", arrayOf(key)).use { c -> if (c.moveToFirst()) c.getString(0) else null }
    fun saveSetting(key: String, value: String) {
        require(key in setOf("business_day_cutoff", "financial_year_start", "currency", "default_printer_preference")) { "Unsupported setting." }
        when (key) {
            "business_day_cutoff" -> require(value.isBlank() || Regex("^(?:[01]\\d|2[0-3]):[0-5]\\d$").matches(value)) { "Business-day cutoff must use HH:mm or be blank." }
            "financial_year_start" -> if (value.isNotBlank()) {
                val parts = value.split('-')
                require(parts.size == 2) { "Financial-year start must use MM-DD or be blank." }
                require(DateTimes.isValidMonthDay(value)) { "Financial-year start must be a valid MM-DD date." }
            }
            "default_printer_preference" -> require(value in setOf("issue_only", "issue_and_print")) { "Choose a supported print preference." }
        }
        db.insertWithOnConflict("settings", null, ContentValues().apply { put("setting_key", key); put("setting_value", value) }, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun todayTotals(): DashboardTotals {
        val (start, end) = DateTimes.todayBounds(setting("business_day_cutoff"))
        val tickets = db.rawQuery("SELECT COUNT(*) FROM tickets WHERE created_at>=? AND created_at<? AND payment_status!='VOIDED'", arrayOf(start.toString(), end.toString())).use { c -> c.moveToFirst(); c.getInt(0) }
        val income = db.rawQuery("SELECT COALESCE(SUM(amount_paise),0) FROM financial_records WHERE record_type='INCOME' AND status='POSTED' AND occurred_at>=? AND occurred_at<?", arrayOf(start.toString(), end.toString())).use { c -> c.moveToFirst(); c.getLong(0) }
        val expenses = db.rawQuery("SELECT COALESCE(SUM(amount_paise),0) FROM financial_records WHERE record_type='EXPENSE' AND status='POSTED' AND occurred_at>=? AND occurred_at<?", arrayOf(start.toString(), end.toString())).use { c -> c.moveToFirst(); c.getLong(0) }
        val pending = db.rawQuery("SELECT COALESCE(SUM(amount_paise),0) FROM financial_records WHERE record_type='INCOME' AND status='DUE' AND occurred_at>=? AND occurred_at<?", arrayOf(start.toString(), end.toString())).use { c -> c.moveToFirst(); c.getLong(0) }
        return DashboardTotals(tickets, income, expenses, pending)
    }

    /** Collect a pending passenger ticket exactly once across the ticket, ledger and cashbook. */
    fun collectTicketPayment(ticketId: Long, receivedBy: String) {
        require(receivedBy in setOf("CASH", "UPI")) { "Choose cash or UPI as the collection method." }
        db.beginTransaction()
        try {
            val ticket = db.rawQuery("SELECT total_paise,payment_status FROM tickets WHERE id=?", arrayOf(ticketId.toString())).use { c ->
                if (!c.moveToFirst()) null else c.getLong(0) to c.getString(1)
            } ?: error("Ticket was not found.")
            require(ticket.second in setOf("PENDING", "DUE")) { "This ticket is not awaiting collection." }
            val now = System.currentTimeMillis()
            val changed = db.update("tickets", ContentValues().apply {
                // Keep the sale-time method intact: reversal chains use it to restore
                // the original CREDIT/UPI_PENDING state after an accounting correction.
                put("payment_status", "PAID")
            }, "id=? AND payment_status IN ('PENDING','DUE')", arrayOf(ticketId.toString()))
            require(changed == 1) { "Ticket collection was already recorded." }
            val ledgerChanged = db.update("financial_records", ContentValues().apply {
                put("status", "POSTED"); put("occurred_at", now)
            }, "source_type='TICKET' AND source_id=? AND record_type='INCOME' AND status='DUE'", arrayOf(ticketId.toString()))
            require(ledgerChanged == 1) { "Pending ticket income record was not found." }
            db.insertOrThrow("cashbook_entries", null, ContentValues().apply {
                put("entry_type", "TICKET_RECEIPT"); put("source_type", "TICKET"); put("source_id", ticketId)
                put("amount_paise", ticket.first); put("direction", "IN"); put("occurred_at", now); put("created_at", now)
                put("note", "Ticket collection · $receivedBy")
            })
            db.setTransactionSuccessful()
        } finally { db.endTransaction() }
    }

    fun pendingTickets(limit: Int = 100): List<TicketReceipt> = db.rawQuery("""SELECT id,serial,route_name_snapshot,from_name_snapshot,to_name_snapshot,
        passenger_count,total_paise,payment_status,created_at FROM tickets WHERE payment_status IN ('PENDING','DUE')
        ORDER BY created_at LIMIT ?""", arrayOf(limit.coerceIn(1, 500).toString())).use { c ->
        buildList { while (c.moveToNext()) add(TicketReceipt(c.getLong(0), c.getString(1), c.getString(2), c.getString(3), c.getString(4), c.getInt(5), c.getLong(6), c.getString(7), c.getLong(8))) }
    }

    fun financialRecords(limit: Int = 50): List<FinancialRecord> = db.rawQuery(
        "SELECT id,record_type,source_type,note,amount_paise,status,occurred_at FROM financial_records ORDER BY occurred_at DESC LIMIT ?",
        arrayOf(limit.coerceIn(1, 200).toString())).use { c ->
        buildList { while (c.moveToNext()) add(FinancialRecord(c.getLong(0), c.getString(1), c.getString(2), c.getString(3), c.getLong(4), c.getString(5), c.getLong(6))) }
    }

    /** Append an opposite-side entry and retain the original financial row for the audit history. */
    fun reverseFinancialRecord(recordId: Long, reason: String) {
        val cleanReason = reason.trim().take(240)
        require(cleanReason.isNotEmpty()) { "Enter a reason for the correction." }
        db.beginTransaction()
        try {
            val original = db.rawQuery("SELECT record_type,source_type,source_id,amount_paise,status FROM financial_records WHERE id=?", arrayOf(recordId.toString())).use { c ->
                if (!c.moveToFirst()) null else FinancialSource(c.getString(0), c.getString(1), c.getLong(2), c.getLong(3), c.getString(4))
            } ?: error("Financial record was not found.")
            require(original.type in setOf("INCOME", "EXPENSE")) { "This record type cannot be reversed here." }
            require(original.status != "REVERSED") { "This financial record is already reversed." }
            val existing = db.rawQuery("SELECT COUNT(*) FROM financial_records WHERE reverses_id=?", arrayOf(recordId.toString())).use { c -> c.moveToFirst(); c.getInt(0) }
            require(existing == 0) { "A correction already exists for this record." }
            var rootSource = original
            var reversalDepth = 0
            while (rootSource.sourceType == "REVERSAL") {
                reversalDepth += 1
                rootSource = financialSource(rootSource.sourceId) ?: error("Original financial source could not be recovered.")
            }
            val now = System.currentTimeMillis()
            val inverseType = if (original.type == "INCOME") "EXPENSE" else "INCOME"
            db.execSQL("UPDATE financial_records SET status='REVERSED' WHERE id=?", arrayOf(recordId))
            val reversalId = db.insertOrThrow("financial_records", null, ContentValues().apply {
                put("record_type", inverseType); put("source_type", "REVERSAL"); put("source_id", recordId)
                put("amount_paise", original.amountPaise); put("status", "POSTED"); put("occurred_at", now); put("created_at", now)
                put("reverses_id", recordId); put("note", "Correction: $cleanReason")
            })
            val cashWasRecorded = when (original.sourceType) {
                "MANUAL_INCOME", "EXPENSE" -> true
                "TICKET" -> db.rawQuery("SELECT payment_method FROM tickets WHERE id=?", arrayOf(original.sourceId.toString())).use { c -> c.moveToFirst() && c.getString(0) == "CASH" }
                "REVERSAL" -> db.rawQuery("SELECT COUNT(*) FROM cashbook_entries WHERE source_type='FINANCIAL_RECORD' AND source_id=?", arrayOf(recordId.toString())).use { c -> c.moveToFirst(); c.getInt(0) > 0 }
                else -> false
            }
            if (cashWasRecorded) db.insertOrThrow("cashbook_entries", null, ContentValues().apply {
                put("entry_type", "FINANCIAL_REVERSAL"); put("source_type", "FINANCIAL_RECORD"); put("source_id", reversalId)
                put("amount_paise", original.amountPaise); put("direction", if (original.type == "INCOME") "OUT" else "IN")
                put("occurred_at", now); put("created_at", now); put("note", cleanReason)
            })
            if (rootSource.sourceType == "TICKET") {
                val method = db.rawQuery("SELECT payment_method FROM tickets WHERE id=?", arrayOf(rootSource.sourceId.toString())).use { c ->
                    if (c.moveToFirst()) c.getString(0) else error("Ticket source could not be recovered.")
                }
                val nextDepth = reversalDepth + 1
                val restoredStatus = if (method == "UPI_PENDING") "PENDING" else if (method == "CREDIT") "DUE" else "PAID"
                val ticketStatus = if (nextDepth % 2 == 1) "VOIDED" else restoredStatus
                db.execSQL("UPDATE tickets SET payment_status=? WHERE id=?", arrayOf(ticketStatus, rootSource.sourceId))
            }
            db.setTransactionSuccessful()
        } finally { db.endTransaction() }
    }

    fun recentTickets(limit: Int = 10): List<TicketReceipt> {
        val rows = mutableListOf<TicketReceipt>()
        db.rawQuery("""SELECT t.id,t.serial,t.route_name_snapshot,t.from_name_snapshot,t.to_name_snapshot,t.passenger_count,t.total_paise,t.payment_status,t.created_at
            FROM tickets t
            ORDER BY t.created_at DESC LIMIT ?""", arrayOf(limit.coerceIn(1, 50).toString())).use { c ->
            while (c.moveToNext()) rows += TicketReceipt(c.getLong(0), c.getString(1), c.getString(2), c.getString(3), c.getString(4), c.getInt(5), c.getLong(6), c.getString(7), c.getLong(8))
        }
        return rows
    }

    private fun ticketByKey(key: String): TicketReceipt? = db.rawQuery("""SELECT t.id,t.serial,t.route_name_snapshot,t.from_name_snapshot,t.to_name_snapshot,t.passenger_count,t.total_paise,t.payment_status,t.created_at
        FROM tickets t WHERE t.idempotency_key=?""", arrayOf(key)).use { c ->
        if (!c.moveToFirst()) null else TicketReceipt(c.getLong(0), c.getString(1), c.getString(2), c.getString(3), c.getString(4), c.getInt(5), c.getLong(6), c.getString(7), c.getLong(8))
    }
    private fun financialSource(id: Long): FinancialSource? = db.rawQuery(
        "SELECT record_type,source_type,source_id,amount_paise,status FROM financial_records WHERE id=?", arrayOf(id.toString())
    ).use { c -> if (!c.moveToFirst()) null else FinancialSource(c.getString(0), c.getString(1), c.getLong(2), c.getLong(3), c.getString(4)) }
    private fun stopAt(routeId: Long, position: Int): StopOption? = db.rawQuery(
        "SELECT s.id,s.name FROM route_stops rs JOIN stops s ON s.id=rs.stop_id WHERE rs.route_id=? AND rs.position=? AND s.archived=0",
        arrayOf(routeId.toString(), position.toString())).use { c -> if (c.moveToFirst()) StopOption(c.getLong(0), c.getString(1)) else null }
    private fun scalarText(sql: String, id: Long): String = db.rawQuery(sql, arrayOf(id.toString())).use { c -> check(c.moveToFirst()); c.getString(0) }
    override fun close() = helper.close()
}
