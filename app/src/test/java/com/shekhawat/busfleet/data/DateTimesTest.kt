package com.shekhawat.busfleet.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class DateTimesTest {
    @Test fun acceptsLeapDayForFinancialYearStart() {
        assertTrue(DateTimes.isValidMonthDay("02-29"))
        assertFalse(DateTimes.isValidMonthDay("02-30"))
        assertFalse(DateTimes.isValidMonthDay("13-01"))
    }

    @Test fun parsesOnlyRealIsoDates() {
        DateTimes.parseIsoDate("2028-02-29")
        assertFails { DateTimes.parseIsoDate("2027-02-29") }
        assertFails { DateTimes.parseIsoDate("2027-2-09") }
    }

    @Test fun businessDayCutoffMovesTheReportingBoundary() {
        val beforeCutoff = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 8, 3, 59, 0); set(Calendar.MILLISECOND, 0) }
        val expectedStart = (beforeCutoff.clone() as Calendar).apply {
            add(Calendar.DAY_OF_MONTH, -1); set(Calendar.HOUR_OF_DAY, 4); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0)
        }.timeInMillis
        assertEquals(expectedStart, DateTimes.businessDayBounds(beforeCutoff.timeInMillis, "04:00").first)

        val atCutoff = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 8, 4, 0, 0); set(Calendar.MILLISECOND, 0) }
        assertEquals(atCutoff.timeInMillis, DateTimes.businessDayBounds(atCutoff.timeInMillis, "04:00").first)
        assertFails { DateTimes.businessDayBounds(atCutoff.timeInMillis, "4:00") }
    }

    private fun assertFails(block: () -> Unit) {
        try { block(); throw AssertionError("Expected date parsing to fail") }
        catch (expected: IllegalArgumentException) { }
    }
}
