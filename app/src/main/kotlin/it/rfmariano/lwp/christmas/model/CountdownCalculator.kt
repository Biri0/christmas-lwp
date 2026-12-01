package it.rfmariano.lwp.christmas.model

import java.time.Duration
import java.time.LocalDate
import java.time.Month
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.ceil

data class CountdownState(
    val days: Long,
    val hours: Int,
    val minutes: Int,
    val seconds: Int,
    val isCelebrationDay: Boolean,
    val targetDate: LocalDate,
) {
    fun formattedHms(): String = "%02d:%02d:%02d".format(hours, minutes, seconds)
}

object CountdownCalculator {

    private val lunarNewYearDates: Map<Int, LocalDate> = mapOf(
        2025 to LocalDate.of(2025, Month.JANUARY, 29),
        2026 to LocalDate.of(2026, Month.FEBRUARY, 17),
        2027 to LocalDate.of(2027, Month.FEBRUARY, 6),
        2028 to LocalDate.of(2028, Month.JANUARY, 26),
        2029 to LocalDate.of(2029, Month.FEBRUARY, 13),
        2030 to LocalDate.of(2030, Month.FEBRUARY, 3),
        2031 to LocalDate.of(2031, Month.JANUARY, 23),
        2032 to LocalDate.of(2032, Month.FEBRUARY, 11),
        2033 to LocalDate.of(2033, Month.JANUARY, 31),
        2034 to LocalDate.of(2034, Month.FEBRUARY, 19),
        2035 to LocalDate.of(2035, Month.FEBRUARY, 8),
        2036 to LocalDate.of(2036, Month.JANUARY, 28),
        2037 to LocalDate.of(2037, Month.FEBRUARY, 15),
        2038 to LocalDate.of(2038, Month.FEBRUARY, 4),
        2039 to LocalDate.of(2039, Month.JANUARY, 24),
        2040 to LocalDate.of(2040, Month.FEBRUARY, 12),
    )

    fun compute(
        event: CountdownEvent,
        customEpochDay: Long,
        daysOnly: Boolean,
        now: ZonedDateTime = ZonedDateTime.now(),
    ): CountdownState {
        val today = now.toLocalDate()
        val zone = now.zone
        val targetDate = resolveTargetDate(event, customEpochDay, today)

        if (today == targetDate) {
            return CountdownState(
                days = 0L,
                hours = 0,
                minutes = 0,
                seconds = 0,
                isCelebrationDay = true,
                targetDate = targetDate,
            )
        }

        val targetStart = targetDate.atStartOfDay(zone)
        val duration = Duration.between(now, targetStart)
        if (duration.isNegative || duration.isZero) {
            return CountdownState(
                days = 0L,
                hours = 0,
                minutes = 0,
                seconds = 0,
                isCelebrationDay = true,
                targetDate = targetDate,
            )
        }

        val totalSeconds = duration.seconds
        if (daysOnly) {
            val roundedUpDays = ceil(totalSeconds / 86_400.0).toLong().coerceAtLeast(1L)
            return CountdownState(
                days = roundedUpDays,
                hours = 0,
                minutes = 0,
                seconds = 0,
                isCelebrationDay = false,
                targetDate = targetDate,
            )
        }

        val days = totalSeconds / 86_400L
        val remAfterDays = totalSeconds % 86_400L
        val hours = (remAfterDays / 3_600L).toInt()
        val minutes = ((remAfterDays % 3_600L) / 60L).toInt()
        val seconds = (remAfterDays % 60L).toInt()

        return CountdownState(
            days = days,
            hours = hours,
            minutes = minutes,
            seconds = seconds,
            isCelebrationDay = false,
            targetDate = targetDate,
        )
    }

    fun resolveTargetDate(
        event: CountdownEvent,
        customEpochDay: Long,
        today: LocalDate,
    ): LocalDate {
        if (event == CountdownEvent.CUSTOM) {
            return LocalDate.ofEpochDay(customEpochDay)
        }
        if (event == CountdownEvent.LUNAR_NEW_YEAR) {
            val thisYear = lunarNewYearDates[today.year] ?: LocalDate.of(today.year, Month.FEBRUARY, 1)
            return if (!today.isAfter(thisYear)) {
                thisYear
            } else {
                lunarNewYearDates[today.year + 1] ?: LocalDate.of(today.year + 1, Month.FEBRUARY, 1)
            }
        }

        val (month, day) = when (event) {
            CountdownEvent.CHRISTMAS_DAY -> Month.DECEMBER to 25
            CountdownEvent.NEW_YEARS_DAY -> Month.JANUARY to 1
            CountdownEvent.CHRISTMAS_EVE -> Month.DECEMBER to 24
            CountdownEvent.CHRISTMAS_JAN_6 -> Month.JANUARY to 6
            CountdownEvent.CHRISTMAS_JAN_7 -> Month.JANUARY to 7
            CountdownEvent.CHRISTMAS_JAN_19 -> Month.JANUARY to 19
            CountdownEvent.NEW_YEAR_JAN_14 -> Month.JANUARY to 14
            CountdownEvent.VALENTINES_DAY -> Month.FEBRUARY to 14
            CountdownEvent.CUSTOM, CountdownEvent.LUNAR_NEW_YEAR -> error("Handled above")
        }

        val candidate = LocalDate.of(today.year, month, day)
        return if (!today.isAfter(candidate)) {
            candidate
        } else {
            LocalDate.of(today.year + 1, month, day)
        }
    }

    /**
     * Returns the celebratory year to display in the Happy New Year scene:
     * in January/February we celebrate the current year; later in the year we look ahead to next year.
     */
    fun happyNewYearDisplayYear(today: LocalDate = LocalDate.now(ZoneId.systemDefault())): Int =
        if (today.monthValue <= 2) today.year else today.year + 1
}
