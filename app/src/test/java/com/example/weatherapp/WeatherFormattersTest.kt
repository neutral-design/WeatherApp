package com.example.weatherapp

import com.example.weatherapp.utils.WeatherFormatters
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WeatherFormattersTest {

    @Test
    fun formatValidTime_convertsUtcToRequestedZone() {
        val formatted = WeatherFormatters.formatValidTime(
            validTime = "2024-11-19T12:00:00Z",
            zoneId = ZoneId.of("Europe/Stockholm")
        )

        assertEquals("19/11 13:00", formatted)
    }

    @Test
    fun extractHour_returnsNullForInvalidFormat() {
        assertNull(WeatherFormatters.extractHour("invalid"))
    }
}
