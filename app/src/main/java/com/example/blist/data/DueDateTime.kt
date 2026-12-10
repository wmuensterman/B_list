package com.example.blist.data

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

object DueDateTime {
    fun combine(datePickerMillis: Long, hour: Int, minute: Int): Long {
        require(hour in 0..23 && minute in 0..59)
        val date = Instant.ofEpochMilli(datePickerMillis).atZone(ZoneOffset.UTC).toLocalDate()
        return date.atTime(hour, minute)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    }

    fun dateOnlyMillis(dateTimeMillis: Long, hasTime: Boolean): Long {
        val zone = if (hasTime) ZoneId.systemDefault() else ZoneOffset.UTC
        val date = Instant.ofEpochMilli(dateTimeMillis).atZone(zone).toLocalDate()
        return date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    }

    fun datePickerMillis(dateTimeMillis: Long, hasTime: Boolean): Long =
        dateOnlyMillis(dateTimeMillis, hasTime)

    fun dateOf(dateTimeMillis: Long, hasTime: Boolean): LocalDate {
        val zone = if (hasTime) ZoneId.systemDefault() else ZoneOffset.UTC
        return Instant.ofEpochMilli(dateTimeMillis).atZone(zone).toLocalDate()
    }
}
