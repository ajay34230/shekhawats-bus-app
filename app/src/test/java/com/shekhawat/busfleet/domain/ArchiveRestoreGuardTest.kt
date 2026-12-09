package com.shekhawat.busfleet.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ArchiveRestoreGuardTest {
    @Test
    fun activeFarePreventsRouteArchiveUntilFareIsArchived() {
        val route = entry("route", FeatureModule.ROUTES.key, mapOf("name" to "Jaipur–Sikar"))
        val fare = entry("fare", FeatureModule.FARES.key, mapOf("route" to "Jaipur–Sikar"))

        assertEquals(
            "Archive this route's active fares before archiving the route.",
            archiveRestoreBlockReason(route, listOf(route, fare)),
        )
        assertNull(archiveRestoreBlockReason(route, listOf(route, fare.withArchived(true))))
    }

    @Test
    fun stopCannotBeArchivedWhileAnUnarchivedRouteUsesIt() {
        val stop = entry("stop", FeatureModule.STOPS.key, mapOf("name" to "Neem Ka Thana"))
        val route = entry("route", FeatureModule.ROUTES.key, mapOf("name" to "Route 1", "stops" to "Jaipur, Neem Ka Thana, Sikar"))

        assertEquals(
            "Cannot archive this stop while an active route uses it.",
            archiveRestoreBlockReason(stop, listOf(stop, route)),
        )
        assertNull(archiveRestoreBlockReason(stop, listOf(stop, route.withArchived(true))))
    }

    @Test
    fun restoringMasterRecordCannotCreateDuplicateActiveName() {
        val archived = entry("old", FeatureModule.ROUTES.key, mapOf("name" to "Route 1")).withArchived(true)
        val active = entry("new", FeatureModule.ROUTES.key, mapOf("name" to " route 1 "))

        assertEquals("An active route already uses this name.", archiveRestoreBlockReason(archived, listOf(archived, active)))
        assertNull(archiveRestoreBlockReason(archived, listOf(archived, active.withArchived(true))))
    }

    @Test
    fun restoringFareCannotCreateDuplicateActiveMatrixRow() {
        val values = mapOf(
            "route" to "Jaipur–Sikar",
            "origin" to "Jaipur",
            "destination" to "Sikar",
            "category" to "Adult",
            "effectiveDate" to "2026-12-01",
        )
        val archived = entry("old", FeatureModule.FARES.key, values).withArchived(true)
        val active = entry("new", FeatureModule.FARES.key, values)

        assertEquals("An active fare already exists for this route and journey.", archiveRestoreBlockReason(archived, listOf(archived, active)))
        assertNull(archiveRestoreBlockReason(archived, listOf(archived, active.withArchived(true))))
    }

    private fun entry(id: String, module: String, fields: Map<String, String>) =
        LocalEntry(id, module, fields, createdAtMillis = id.hashCode().toLong())
}
