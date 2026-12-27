package com.fakestore.profile.domain.model

import java.util.Calendar
import java.util.Locale

object ReminderTime {
    private val format = Regex("[0-9]{2}:[0-9]{2}")

    fun parse(value: String): Pair<Int, Int>? {
        if (!format.matches(value)) return null
        val hour = value.substring(0, 2).toInt()
        val minute = value.substring(3, 5).toInt()
        return if (hour in 0..23 && minute in 0..59) hour to minute else null
    }

    fun format(hour: Int, minute: Int): String =
        String.format(Locale.ROOT, "%02d:%02d", hour, minute)

    fun todayMillis(value: String, now: Calendar = Calendar.getInstance()): Long? {
        val (hour, minute) = parse(value) ?: return null
        val time = now.clone() as Calendar
        time.set(Calendar.HOUR_OF_DAY, hour)
        time.set(Calendar.MINUTE, minute)
        time.set(Calendar.SECOND, 0)
        time.set(Calendar.MILLISECOND, 0)
        return time.timeInMillis.takeIf { it > now.timeInMillis }
    }
}
