package dev.mariinkys.openPillReminder.model

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * Converts the value of Material 3's `DatePickerState.selectedDateMillis` to the date the user picked.
 *
 * The picker reports the start of the selected day in UTC, so it has to be read back in UTC. Using
 * the device time zone would return the previous day anywhere west of UTC (#28).
 */
fun datePickerMillisToLocalDate(utcMillis: Long): LocalDate =
    Instant.ofEpochMilli(utcMillis).atZone(ZoneOffset.UTC).toLocalDate()
