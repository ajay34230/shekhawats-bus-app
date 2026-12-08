package com.shekhawat.busfleet.data

import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** Calendar utilities kept compatible with the app's API 24 minimum. */
internal object DateTimes {
    fun todayBounds(cutoff: String? = null): Pair<Long, Long> = businessDayBounds(System.currentTimeMillis(), cutoff)

    fun businessDayBounds(nowMillis: Long, cutoff: String?): Pair<Long, Long> {
        val normalizedCutoff = cutoff?.takeIf { it.isNotBlank() }
        require(normalizedCutoff == null || Regex("^(?:[01]\\d|2[0-3]):[0-5]\\d$").matches(normalizedCutoff)) { "Business-day cutoff must use HH:mm." }
        val parts = normalizedCutoff?.split(':')
        val hour = parts?.getOrNull(0)?.toIntOrNull() ?: 0
        val minute = parts?.getOrNull(1)?.toIntOrNull() ?: 0
        val calendar = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, hour); set(Calendar.MINUTE, minute); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        if (nowMillis < calendar.timeInMillis) calendar.add(Calendar.DAY_OF_MONTH, -1)
        val start = calendar.timeInMillis
        calendar.add(Calendar.DAY_OF_MONTH, 1)
        return start to calendar.timeInMillis
    }

    fun parseIsoDate(value: String): Long {
        require(Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(value)) { "Use a real date in YYYY-MM-DD format." }
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply { isLenient = false }
        val position = ParsePosition(0)
        val date = requireNotNull(formatter.parse(value, position)) { "Use a real date in YYYY-MM-DD format." }
        require(position.index == value.length) { "Use a real date in YYYY-MM-DD format." }
        val calendar = Calendar.getInstance().apply { time = date }
        calendar.set(Calendar.HOUR_OF_DAY, 0); calendar.set(Calendar.MINUTE, 0); calendar.set(Calendar.SECOND, 0); calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    fun formatDate(epochMillis: Long): String = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(Date(epochMillis))

    fun isValidMonthDay(value: String): Boolean = runCatching { parseIsoDate("2000-$value") }.isSuccess
}
