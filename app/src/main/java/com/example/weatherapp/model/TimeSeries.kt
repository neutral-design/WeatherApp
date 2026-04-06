package com.example.weatherapp.model

data class TimeSeries(
    val time: String,
    val intervalParametersStartTime: String?,
    val data: WeatherDataPoint
)
