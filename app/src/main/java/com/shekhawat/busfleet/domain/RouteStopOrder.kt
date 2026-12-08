package com.shekhawat.busfleet.domain

/** Keeps the existing comma-separated route field readable while editing its ordered stops. */
object RouteStopOrder {
    fun parse(value: String): List<String> = value.split(',').map(String::trim).filter(String::isNotEmpty)

    fun encode(stops: List<String>): String = stops.joinToString(", ")

    /** Moves one stop occurrence to a final list position without collapsing repeated loop stops. */
    fun move(stops: List<String>, fromIndex: Int, toIndex: Int): List<String> {
        if (fromIndex !in stops.indices || toIndex !in stops.indices || fromIndex == toIndex) return stops
        return stops.toMutableList().apply { add(toIndex, removeAt(fromIndex)) }
    }
}
