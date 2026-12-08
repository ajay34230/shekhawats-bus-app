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
}
