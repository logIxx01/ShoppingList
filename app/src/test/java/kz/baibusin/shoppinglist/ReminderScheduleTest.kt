package kz.baibusin.shoppinglist

import kz.baibusin.shoppinglist.domain.ReminderSchedule
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Duration
import java.time.LocalDateTime

class ReminderScheduleTest {

    // 9 декабря 2026 года — среда
    private val wednesdayMorning = LocalDateTime.of(2026, 12, 9, 8, 30)

    @Test
    fun sameDayBeforeReminderHour_firesToday() {
        val delay = ReminderSchedule.delayUntilNext(wednesdayMorning, dayOfWeek = 3)
        assertEquals(Duration.ofMinutes(90), delay)
    }

    @Test
    fun sameDayAfterReminderHour_firesNextWeek() {
        val afternoon = wednesdayMorning.withHour(15).withMinute(0)
        val delay = ReminderSchedule.delayUntilNext(afternoon, dayOfWeek = 3)
        assertEquals(Duration.ofDays(7).minusHours(5), delay)
    }

    @Test
    fun laterDayThisWeek_firesOnThatDay() {
        // Суббота, 12 декабря 2026, 10:00
        val delay = ReminderSchedule.delayUntilNext(wednesdayMorning, dayOfWeek = 6)
        assertEquals(Duration.between(wednesdayMorning, LocalDateTime.of(2026, 12, 12, 10, 0)), delay)
    }

    @Test
    fun earlierDay_firesNextWeek() {
        // Понедельник, 14 декабря 2026, 10:00
        val delay = ReminderSchedule.delayUntilNext(wednesdayMorning, dayOfWeek = 1)
        assertEquals(Duration.between(wednesdayMorning, LocalDateTime.of(2026, 12, 14, 10, 0)), delay)
    }

    @Test
    fun exactlyAtReminderTime_firesNextWeek() {
        val exactly = wednesdayMorning.withHour(10).withMinute(0)
        assertEquals(Duration.ofDays(7), ReminderSchedule.delayUntilNext(exactly, dayOfWeek = 3))
    }
}
