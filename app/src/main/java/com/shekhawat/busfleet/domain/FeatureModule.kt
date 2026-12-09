package com.shekhawat.busfleet.domain

data class FieldSpec(
    val key: String,
    val label: String,
    val required: Boolean = true,
    val multiline: Boolean = false,
    val defaultValue: String = "",
    val choices: List<String> = emptyList(),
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
        FieldSpec("internalCode", "Internal fleet code", required = false),
        FieldSpec("name", "Bus name", required = false),
        FieldSpec("model", "Model", required = false),
        FieldSpec("type", "Vehicle type", required = false, choices = listOf("Ordinary", "AC", "Sleeper", "AC Sleeper", "Mini bus")),
        FieldSpec("fuelType", "Fuel type", required = false, choices = listOf("Diesel", "CNG", "Petrol", "Electric", "Other")),
        FieldSpec("capacity", "Passenger capacity"),
        FieldSpec("odometer", "Odometer reading", required = false),
        FieldSpec("depot", "Depot", required = false),
        FieldSpec("status", "Status", defaultValue = "Active", choices = listOf("Active", "Maintenance", "Retired")),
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
        FieldSpec("status", "Status", defaultValue = "Active", choices = listOf("Active", "Draft", "Paused")),
    )),
    FARES("fares", "Fare matrix", "Origin–destination fare rows", listOf(
        FieldSpec("route", "Route"),
        FieldSpec("origin", "Origin stop"),
        FieldSpec("destination", "Destination stop"),
        FieldSpec("category", "Fare category", defaultValue = "Adult", choices = listOf("Adult", "Child", "Luggage", "Other")),
        FieldSpec("effectiveDate", "Effective from (YYYY-MM-DD)", required = false),
    )),
    INCOME("income", "Income", "Record route or other income", listOf(
        FieldSpec("category", "Income category", choices = listOf("Route collection", "Parcel", "Hire", "Other")),
        FieldSpec("date", "Date (YYYY-MM-DD)"),
        FieldSpec("route", "Route / source", required = false),
        FieldSpec("origin", "Boarding stop", required = false),
        FieldSpec("destination", "Drop stop", required = false),
        FieldSpec("passengerCount", "Passengers", required = false, defaultValue = "1"),
        FieldSpec("paymentMethod", "Method (Cash / UPI / Other)", defaultValue = "Cash", choices = listOf("Cash", "UPI", "Bank", "Other")),
        FieldSpec("note", "Note", required = false, multiline = true),
    ), financial = true),
    EXPENSE("expense", "Expense", "Record fuel and other expenses", listOf(
        FieldSpec("category", "Expense category", choices = listOf("Fuel", "Maintenance", "Toll", "Permit", "Staff", "Other")),
        FieldSpec("date", "Date (YYYY-MM-DD)"),
        FieldSpec("bus", "Bus / vehicle", required = false),
        FieldSpec("vendor", "Vendor", required = false),
        FieldSpec("paymentMethod", "Method (Cash / UPI / Other)", defaultValue = "Cash", choices = listOf("Cash", "UPI", "Bank", "Other")),
        FieldSpec("note", "Note", required = false, multiline = true),
    ), financial = true),
    REMINDERS("reminders", "Reminders", "Due dates and follow-up notes", listOf(
        FieldSpec("title", "Reminder"),
        FieldSpec("date", "Due date (YYYY-MM-DD)"),
        FieldSpec("notifyTime", "Phone alert time (HH:MM, optional)", required = false),
        FieldSpec("category", "Category", required = false),
        FieldSpec("notes", "Notes", required = false, multiline = true),
        FieldSpec("status", "Status", defaultValue = "Pending", choices = listOf("Pending", "Done")),
    ));

    companion object {
        fun fromKey(key: String): FeatureModule? = entries.firstOrNull { it.key == key }
    }
}
