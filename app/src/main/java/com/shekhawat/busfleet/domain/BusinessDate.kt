package com.shekhawat.busfleet.domain

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/** Calendar date used for a bus business day; before the configured cutoff belongs to yesterday. */
fun currentBusinessDate(cutoff: String, now: LocalDateTime = LocalDateTime.now()): LocalDate {
    if (!ReminderTime.isValidTime(cutoff)) return now.toLocalDate()
    val cutoffTime = LocalTime.parse(cutoff)
    return if (now.toLocalTime().isBefore(cutoffTime)) now.toLocalDate().minusDays(1) else now.toLocalDate()
}
