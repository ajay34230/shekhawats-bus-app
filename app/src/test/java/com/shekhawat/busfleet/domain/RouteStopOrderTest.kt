package com.shekhawat.busfleet.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class RouteStopOrderTest {
    @Test fun orderedStopsCanRepeatForLoopRoutes() {
        val stops = RouteStopOrder.parse("Depot, Market, Depot")

        assertEquals(listOf("Depot", "Market", "Depot"), stops)
        assertEquals("Depot, Market, Depot", RouteStopOrder.encode(stops))
    }

    @Test fun moveChangesOnlyTheSelectedOccurrence() {
        val moved = RouteStopOrder.move(listOf("Depot", "Market", "Depot"), fromIndex = 1, toIndex = 2)

        assertEquals(listOf("Depot", "Depot", "Market"), moved)
        assertEquals(listOf("Depot", "Market"), RouteStopOrder.move(listOf("Depot", "Market"), 0, 4))
    }
}
