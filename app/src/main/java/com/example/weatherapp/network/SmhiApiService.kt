package com.example.weatherapp.network

import com.example.weatherapp.model.WeatherApiResponse
import retrofit2.http.GET
import retrofit2.http.Path

interface SmhiApiService {
    @GET("api/category/snow1g/version/1/geotype/point/lon/{lon}/lat/{lat}/data.json")
    suspend fun getWeatherForecast(
        @Path("lat") latitude: Float,
        @Path("lon") longitude: Float
    ): WeatherApiResponse
}
