package com.shekhawat.busfleet.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ArchiveStateTest {
    @Test fun archiveAndRestorePreserveTheRecordAndItsOtherFields() {
        val original = LocalEntry(
            id = "bus-1",
            moduleKey = "fleet",
            fields = mapOf("registration" to "RJ14AB1234", "capacity" to "42"),
            createdAtMillis = 7L,
        )

        val archived = original.withArchived(true)
        val restored = archived.withArchived(false)

        assertTrue(archived.isArchived())
        assertFalse(restored.isArchived())
        assertEquals(original.id, restored.id)
        assertEquals("RJ14AB1234", restored.fields["registration"])
        assertEquals("42", restored.fields["capacity"])
        assertEquals(7L, restored.createdAtMillis)
    }
}
