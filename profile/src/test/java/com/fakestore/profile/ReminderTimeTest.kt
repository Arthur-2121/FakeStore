package com.fakestore.profile

import com.fakestore.profile.domain.model.ReminderTime
import org.junit.Assert.*
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class ReminderTimeTest {
    @Test
    fun validTime() {
        assertEquals(0 to 0, ReminderTime.parse("00:00"))
        assertEquals(9 to 5, ReminderTime.parse("09:05"))
        assertEquals(23 to 59, ReminderTime.parse("23:59"))
        assertEquals("09:05", ReminderTime.format(9, 5))
    }

    @Test
    fun invalidTime() {
        for (value in listOf("", "abc", "9:05", "24:00", "12:60", "12-05", " 09:05")) {
            assertNull(value, ReminderTime.parse(value))
        }
    }

    @Test
    fun alarmIsToday() {
        val now = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(2026, Calendar.DECEMBER, 22, 10, 15, 20)
        }
        val expected = (now.clone() as Calendar).apply {
            set(Calendar.MINUTE, 16)
            set(Calendar.SECOND, 0)
        }
        assertEquals(expected.timeInMillis, ReminderTime.todayMillis("10:16", now))
        assertNull(ReminderTime.todayMillis("10:15", now))
        assertNull(ReminderTime.todayMillis("09:00", now))
        assertEquals(20, now.get(Calendar.SECOND))
    }
}
