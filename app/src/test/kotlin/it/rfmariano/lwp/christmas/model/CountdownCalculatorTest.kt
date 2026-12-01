package it.rfmariano.lwp.christmas.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.Month
import java.time.ZoneOffset
import java.time.ZonedDateTime

class CountdownCalculatorTest {

    @Test
    fun christmasDayCountdownBeforeChristmas() {
        val now = ZonedDateTime.of(2026, 12, 1, 12, 0, 0, 0, ZoneOffset.UTC)
        val state = CountdownCalculator.compute(
            event = CountdownEvent.CHRISTMAS_DAY,
            customEpochDay = 0L,
            daysOnly = false,
            now = now,
        )
        assertFalse(state.isCelebrationDay)
        assertEquals(23L, state.days)
        assertEquals(12, state.hours)
        assertEquals(0, state.minutes)
        assertEquals(0, state.seconds)
        assertEquals("12:00:00", state.formattedHms())
    }

    @Test
    fun daysOnlyRoundsUpToWholeDay() {
        val now = ZonedDateTime.of(2026, 12, 1, 12, 0, 0, 0, ZoneOffset.UTC)
        val state = CountdownCalculator.compute(
            event = CountdownEvent.CHRISTMAS_DAY,
            customEpochDay = 0L,
            daysOnly = true,
            now = now,
        )
        assertEquals(24L, state.days)
        assertEquals(0, state.hours)
    }

    @Test
    fun celebrationDayReturnsZeroAndFlag() {
        val now = ZonedDateTime.of(2026, 12, 25, 10, 30, 0, 0, ZoneOffset.UTC)
        val state = CountdownCalculator.compute(
            event = CountdownEvent.CHRISTMAS_DAY,
            customEpochDay = 0L,
            daysOnly = false,
            now = now,
        )
        assertTrue(state.isCelebrationDay)
        assertEquals(0L, state.days)
    }

    @Test
    fun rolloverAfterEventMovesToNextYear() {
        val today = LocalDate.of(2026, Month.DECEMBER, 26)
        val target = CountdownCalculator.resolveTargetDate(CountdownEvent.CHRISTMAS_DAY, 0L, today)
        assertEquals(LocalDate.of(2027, Month.DECEMBER, 25), target)
    }

    @Test
    fun lunarNewYearDatesMatchKnownCalendar() {
        val dec2026 = LocalDate.of(2026, Month.DECEMBER, 1)
        val target2027 = CountdownCalculator.resolveTargetDate(CountdownEvent.LUNAR_NEW_YEAR, 0L, dec2026)
        assertEquals(LocalDate.of(2027, Month.FEBRUARY, 6), target2027)

        val jan2026 = LocalDate.of(2026, Month.JANUARY, 15)
        val target2026 = CountdownCalculator.resolveTargetDate(CountdownEvent.LUNAR_NEW_YEAR, 0L, jan2026)
        assertEquals(LocalDate.of(2026, Month.FEBRUARY, 17), target2026)
    }

    @Test
    fun customCountdownUsesProvidedEpochDay() {
        val customTarget = LocalDate.of(2027, Month.MAY, 15)
        val now = ZonedDateTime.of(2027, 5, 10, 0, 0, 0, 0, ZoneOffset.UTC)
        val state = CountdownCalculator.compute(
            event = CountdownEvent.CUSTOM,
            customEpochDay = customTarget.toEpochDay(),
            daysOnly = false,
            now = now,
        )
        assertEquals(5L, state.days)
        assertEquals(customTarget, state.targetDate)
    }

    @Test
    fun happyNewYearDisplayYearAdaptsByMonth() {
        assertEquals(2027, CountdownCalculator.happyNewYearDisplayYear(LocalDate.of(2026, 12, 1)))
        assertEquals(2027, CountdownCalculator.happyNewYearDisplayYear(LocalDate.of(2027, 1, 15)))
        assertEquals(2027, CountdownCalculator.happyNewYearDisplayYear(LocalDate.of(2027, 2, 10)))
    }
}
