package com.example.weatherapp.utils

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object WeatherFormatters {
    private val displayFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("dd/MM HH:mm", Locale.getDefault())

    fun formatValidTime(validTime: String?, zoneId: ZoneId = ZoneId.systemDefault()): String {
        if (validTime.isNullOrBlank()) {
            return "N/A"
        }

        return runCatching {
            displayFormatter.withZone(zoneId).format(Instant.parse(validTime))
        }.getOrDefault("N/A")
    }

    fun extractHour(formattedTime: String): Int? {
        return formattedTime.substringAfter(' ', "").substringBefore(':').toIntOrNull()
    }
}
