package com.shekhawat.busfleet.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FeatureModuleTest {
    @Test fun phoneReminderTimeIsOptionalAndDueDateIsRequired() {
        val reminderFields = FeatureModule.REMINDERS.fields.associateBy(FieldSpec::key)

        assertNotNull(reminderFields["notifyTime"])
        assertFalse(requireNotNull(reminderFields["notifyTime"]).required)
        assertTrue(requireNotNull(reminderFields["date"]).required)
    }

    @Test fun commonEntryFieldsOfferSimpleChoicesAndKeepSafeDefaults() {
        val income = FeatureModule.INCOME.fields.associateBy(FieldSpec::key)
        val expense = FeatureModule.EXPENSE.fields.associateBy(FieldSpec::key)
        val reminder = FeatureModule.REMINDERS.fields.associateBy(FieldSpec::key)

        assertTrue(requireNotNull(income["paymentMethod"]).choices.containsAll(listOf("Cash", "UPI", "Bank", "Other")))
        assertTrue(requireNotNull(expense["category"]).choices.containsAll(listOf("Fuel", "Maintenance", "Toll", "Permit", "Staff", "Other")))
        assertTrue(requireNotNull(reminder["status"]).choices.containsAll(listOf("Pending", "Done")))
        assertTrue(requireNotNull(income["paymentMethod"]).defaultValue == "Cash")
    }

    @Test fun fleetEntryCapturesVehicleProfileAndStatusChoices() {
        val fields = FeatureModule.FLEET.fields.associateBy(FieldSpec::key)

        assertTrue(fields.keys.containsAll(listOf("registration", "internalCode", "model", "type", "fuelType", "capacity", "odometer", "depot", "status")))
        assertTrue(requireNotNull(fields["status"]).choices.containsAll(listOf("Active", "Maintenance", "Retired")))
    }
}
