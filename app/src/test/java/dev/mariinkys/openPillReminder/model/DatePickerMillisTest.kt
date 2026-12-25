package dev.mariinkys.openPillReminder.model

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.TimeZone

class DatePickerMillisTest {
    private lateinit var originalTimeZone: TimeZone

    @Before
    fun saveTimeZone() {
        originalTimeZone = TimeZone.getDefault()
    }

    @After
    fun restoreTimeZone() {
        TimeZone.setDefault(originalTimeZone)
    }

    @Test
    fun `picked date is kept in every device time zone`() {
        val year = generateSequence(LocalDate.of(2026, 1, 1)) { it.plusDays(1) }.take(365).toList()

        for (zoneId in timeZones) {
            TimeZone.setDefault(TimeZone.getTimeZone(zoneId))

            for (date in year) {
                assertEquals(zoneId, date, datePickerMillisToLocalDate(pickerMillis(date)))
            }
        }
    }

    @Test
    fun `reminders follow the picked date in every device time zone`() {
        val pickedDate = LocalDate.of(2026, 1, 4)

        for (zoneId in timeZones) {
            TimeZone.setDefault(TimeZone.getTimeZone(zoneId))
            val settings = SettingsState(
                pillReminderEnabled = true,
                activePills = 21,
                breakDays = 7,
                placebo = false,
                firstPillDate = datePickerMillisToLocalDate(pickerMillis(pickedDate)),
            )
            fun sendsOn(date: LocalDate) =
                PillReminderPolicy.shouldSend(settings, date, alreadyTaken = false)

            assertFalse("$zoneId: day before the pack", sendsOn(LocalDate.of(2026, 1, 3)))
            assertTrue("$zoneId: first active pill", sendsOn(LocalDate.of(2026, 1, 4)))
            assertTrue("$zoneId: last active pill", sendsOn(LocalDate.of(2026, 1, 24)))
            assertFalse("$zoneId: first break day", sendsOn(LocalDate.of(2026, 1, 25)))
            assertFalse("$zoneId: last break day", sendsOn(LocalDate.of(2026, 1, 31)))
            assertTrue("$zoneId: next pack", sendsOn(LocalDate.of(2026, 2, 1)))
        }
    }

    /** Material 3's DatePicker reports the start of the selected day in UTC. */
    private fun pickerMillis(date: LocalDate): Long =
        date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

    private val timeZones = listOf(
        "Pacific/Pago_Pago",
        "America/Los_Angeles",
        "America/Mexico_City",
        "America/New_York",
        "America/Sao_Paulo",
        "UTC",
        "Europe/Madrid",
        "Asia/Kolkata",
        "Asia/Tokyo",
        "Pacific/Kiritimati",
    )
}
