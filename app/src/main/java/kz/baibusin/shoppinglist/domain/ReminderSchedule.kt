package kz.baibusin.shoppinglist.domain

import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDateTime
import java.time.temporal.TemporalAdjusters

/**
 * Расчёт времени еженедельного напоминания о покупках.
 * Чистая функция без Android-зависимостей — покрыта unit-тестами.
 */
object ReminderSchedule {

    /** Во сколько приходит напоминание (часы, местное время). */
    const val REMINDER_HOUR = 10

    /**
     * Сколько ждать до ближайшего напоминания.
     * @param dayOfWeek 1 — понедельник … 7 — воскресенье.
     * Если сегодня нужный день, но время уже прошло, — через неделю.
     */
    fun delayUntilNext(now: LocalDateTime, dayOfWeek: Int, hour: Int = REMINDER_HOUR): Duration {
        val target = DayOfWeek.of(dayOfWeek.coerceIn(1, 7))
        var next = now.with(TemporalAdjusters.nextOrSame(target))
            .withHour(hour).withMinute(0).withSecond(0).withNano(0)
        if (!next.isAfter(now)) next = next.plusWeeks(1)
        return Duration.between(now, next)
    }

    /** Короткие названия дней для переключателя в настройках. */
    val shortDayNames = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")

    /** Полное название дня в форме «в субботу». */
    fun dayInAccusative(dayOfWeek: Int): String = when (dayOfWeek) {
        1 -> "в понедельник"
        2 -> "во вторник"
        3 -> "в среду"
        4 -> "в четверг"
        5 -> "в пятницу"
        6 -> "в субботу"
        else -> "в воскресенье"
    }
}
