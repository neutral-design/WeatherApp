package com.example.weatherapp.repository

import android.content.Context
import android.util.Log
import com.example.weatherapp.model.ParsedWeatherData
import com.example.weatherapp.model.ParsedWeatherResult
import com.example.weatherapp.model.PlaceSuggestion
import com.example.weatherapp.model.TimeSeries
import com.example.weatherapp.network.LocationSearchApiService
import com.example.weatherapp.network.SmhiApiService
import com.example.weatherapp.utils.DataStorage
import com.example.weatherapp.utils.WeatherFormatters
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import retrofit2.HttpException

class WeatherRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val locationSearchApi: LocationSearchApiService,
    private val smhiApiService: SmhiApiService
) {
    suspend fun searchPlace(query: String): List<PlaceSuggestion> {
        return locationSearchApi.searchPlace(query)
    }

    suspend fun fetchWeather(latitude: Float, longitude: Float): ParsedWeatherResult {
        if (!areCoordinatesValid(latitude, longitude)) {
            throw IllegalArgumentException("Coordinates out of bounds")
        }

        return try {
            val response = smhiApiService.getWeatherForecast(latitude, longitude)
            Log.d("WeatherRepository", "Fetched weather from server: $response")

            val parsedData = response.timeSeries?.map { timeSeries ->
                parseTimeSeries(timeSeries)
            }.orEmpty()

            val result = ParsedWeatherResult(
                weatherData = parsedData,
                coordinates = response.geometry?.coordinates.orEmpty()
            )

            saveWeatherData(result)
            result
        } catch (e: HttpException) {
            Log.e("WeatherRepository", "HTTP error fetching weather data", e)
            loadWeatherData()?.copy(source = "Saved data")
                ?: throw IllegalStateException(
                    "SMHI request failed with HTTP ${e.code()}: ${e.message()}",
                    e
                )
        } catch (e: IOException) {
            Log.e("WeatherRepository", "Network error fetching weather data", e)
            loadWeatherData()?.copy(source = "Saved data")
                ?: throw IllegalStateException(
                    "Network error while contacting SMHI. Please try again.",
                    e
                )
        } catch (e: Exception) {
            Log.e("WeatherRepository", "Error fetching weather data", e)
            loadWeatherData()?.copy(source = "Saved data")
                ?: throw IllegalStateException(
                    "Could not parse the response from SMHI.",
                    e
                )
        }
    }

    /**
     * Approximate bounding box for the supported SMHI forecast area.
     * https://opendata.smhi.se/apidocs/metfcst/geographic_area.html
     */
    private fun areCoordinatesValid(latitude: Float, longitude: Float): Boolean {
        val isLatValid = latitude in 52.500440..70.740996
        val isLonValid = longitude in -8.541278..37.848053
        return isLatValid && isLonValid
    }

    private fun parseTimeSeries(timeSeries: TimeSeries): ParsedWeatherData {
        val data = timeSeries.data

        return ParsedWeatherData(
            temperature = data.air_temperature,
            cloudCoverage = data.cloud_area_fraction,
            windSpeed = data.wind_speed,
            windDirection = data.wind_from_direction,
            weatherSymbol = data.symbol_code,
            formattedTime = WeatherFormatters.formatValidTime(timeSeries.time)
        )
    }

    fun saveWeatherData(weatherResult: ParsedWeatherResult) {
        DataStorage.saveWeatherData(context, weatherResult)
    }

    fun loadWeatherData(): ParsedWeatherResult? {
        return DataStorage.loadWeatherData(context)
    }
}
