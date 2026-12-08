package com.shekhawat.busfleet.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReminderTimeTest {
    @Test fun acceptsAndParsesAChosenLocalReminderTime() {
        assertTrue(ReminderTime.isValidTime("09:30"))
        assertEquals("2026-12-09T09:30", ReminderTime.occurrence("2026-12-09", "09:30").toString())
    }

    @Test fun rejectsMissingOrInvalidTimeAndDate() {
        assertFalse(ReminderTime.isValidTime(""))
        assertFalse(ReminderTime.isValidTime("9:30"))
        assertFalse(ReminderTime.isValidTime("24:00"))
        assertNull(ReminderTime.occurrence("2026-02-30", "09:30"))
    }
}
