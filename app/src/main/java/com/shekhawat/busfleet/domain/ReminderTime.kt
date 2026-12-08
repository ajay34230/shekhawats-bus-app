package com.shekhawat.busfleet.domain

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

object ReminderTime {
    fun isValidTime(value: String): Boolean =
        value.matches(Regex("\\d{2}:\\d{2}")) && runCatching { LocalTime.parse(value) }.isSuccess

    fun occurrence(date: String, time: String): LocalDateTime? = runCatching {
        LocalDateTime.of(LocalDate.parse(date), LocalTime.parse(time))
    }.getOrNull()
}
