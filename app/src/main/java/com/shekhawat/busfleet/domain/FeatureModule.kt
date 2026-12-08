package com.shekhawat.busfleet.domain

data class FieldSpec(
    val key: String,
    val label: String,
    val required: Boolean = true,
    val multiline: Boolean = false,
    val defaultValue: String = "",
)

enum class FeatureModule(
    val key: String,
    val title: String,
    val description: String,
    val fields: List<FieldSpec>,
    val financial: Boolean = false,
) {
    FLEET("fleet", "Fleet", "Buses and vehicle details", listOf(
        FieldSpec("registration", "Registration number"),
        FieldSpec("name", "Bus name", required = false),
        FieldSpec("capacity", "Passenger capacity"),
        FieldSpec("odometer", "Odometer reading", required = false),
        FieldSpec("notes", "Notes", required = false, multiline = true),
    )),
    STOPS("stops", "Stops", "Stops and station names", listOf(
        FieldSpec("name", "Stop name"),
        FieldSpec("area", "Area / town", required = false),
        FieldSpec("code", "Short code", required = false),
        FieldSpec("notes", "Notes", required = false, multiline = true),
    )),
    ROUTES("routes", "Routes", "Routes and their stop sequence", listOf(
        FieldSpec("name", "Route name"),
        FieldSpec("origin", "Origin"),
        FieldSpec("destination", "Destination"),
        FieldSpec("stops", "Stops in order (comma separated)", required = false, multiline = true),
        FieldSpec("status", "Status", defaultValue = "Active"),
    )),
    FARES("fares", "Fare matrix", "Origin–destination fare rows", listOf(
        FieldSpec("route", "Route"),
        FieldSpec("origin", "Origin stop"),
        FieldSpec("destination", "Destination stop"),
        FieldSpec("category", "Fare category", defaultValue = "Adult"),
        FieldSpec("effectiveDate", "Effective from (YYYY-MM-DD)", required = false),
    )),
    INCOME("income", "Income", "Record route or other income", listOf(
        FieldSpec("category", "Income category"),
        FieldSpec("date", "Date (YYYY-MM-DD)"),
        FieldSpec("route", "Route / source", required = false),
        FieldSpec("paymentMethod", "Method (Cash / UPI / Other)", defaultValue = "Cash"),
        FieldSpec("note", "Note", required = false, multiline = true),
    ), financial = true),
    EXPENSE("expense", "Expense", "Record fuel and other expenses", listOf(
        FieldSpec("category", "Expense category"),
        FieldSpec("date", "Date (YYYY-MM-DD)"),
        FieldSpec("bus", "Bus / vehicle", required = false),
        FieldSpec("vendor", "Vendor", required = false),
        FieldSpec("paymentMethod", "Method (Cash / UPI / Other)", defaultValue = "Cash"),
        FieldSpec("note", "Note", required = false, multiline = true),
    ), financial = true),
    REMINDERS("reminders", "Reminders", "Due dates and follow-up notes", listOf(
        FieldSpec("title", "Reminder"),
        FieldSpec("date", "Due date (YYYY-MM-DD)"),
        FieldSpec("notifyTime", "Phone alert time (HH:MM, optional)", required = false),
        FieldSpec("category", "Category", required = false),
        FieldSpec("notes", "Notes", required = false, multiline = true),
        FieldSpec("status", "Status", defaultValue = "Pending"),
    ));

    companion object {
        fun fromKey(key: String): FeatureModule? = entries.firstOrNull { it.key == key }
    }
}
