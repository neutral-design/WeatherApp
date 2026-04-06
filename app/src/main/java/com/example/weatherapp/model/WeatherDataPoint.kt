package com.example.weatherapp.model

data class WeatherDataPoint(
    val air_temperature: Float?,
    val wind_from_direction: Int?,
    val wind_speed: Float?,
    val cloud_area_fraction: Int?,
    val symbol_code: Int?
)
