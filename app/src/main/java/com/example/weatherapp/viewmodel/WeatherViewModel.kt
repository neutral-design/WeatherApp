package com.example.weatherapp.viewmodel

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.model.ParsedWeatherResult
import com.example.weatherapp.model.PlaceSuggestion
import com.example.weatherapp.repository.FavoriteRepository
import com.example.weatherapp.repository.WeatherRepository
import com.example.weatherapp.utils.LocationUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class WeatherViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: WeatherRepository,
    private val favoriteRepository: FavoriteRepository,
    private val locationUtils: LocationUtils
) : ViewModel() {

    private val _favorites = MutableLiveData<List<PlaceSuggestion>>(emptyList())
    val favorites: LiveData<List<PlaceSuggestion>> = _favorites

    private val _weatherResult = MutableLiveData<ParsedWeatherResult?>()
    val weatherResult: LiveData<ParsedWeatherResult?> = _weatherResult

    private val _errorMessage = MutableLiveData<String?>(null)
    val errorMessage: LiveData<String?> = _errorMessage

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _latitude = MutableLiveData("")
    val latitude: LiveData<String> = _latitude

    private val _longitude = MutableLiveData("")
    val longitude: LiveData<String> = _longitude

    private val _placeSuggestions = MutableLiveData<List<PlaceSuggestion>>(emptyList())
    val placeSuggestions: LiveData<List<PlaceSuggestion>> = _placeSuggestions

    init {
        loadSavedWeatherData()
        loadFavorites()
    }

    fun loadFavorites() {
        _favorites.value = favoriteRepository.getFavorites(context)
    }

    fun addFavorite(placeSuggestion: PlaceSuggestion) {
        favoriteRepository.addFavorite(context, placeSuggestion)
        loadFavorites()
    }

    fun removeFavorite(geonameid: Int) {
        favoriteRepository.removeFavorite(context, geonameid)
        loadFavorites()
    }

    fun fetchWeather(latitude: Float, longitude: Float) {
        viewModelScope.launch {
            if (isNetworkAvailable()) {
                _isLoading.value = true
                _errorMessage.value = null

                try {
                    val result = repository.fetchWeather(latitude, longitude)
                    _weatherResult.value = result
                    _errorMessage.value = if (result.source == "Saved data") {
                        "Could not refresh the forecast. Showing the last saved result."
                    } else {
                        null
                    }
                } catch (e: Exception) {
                    _weatherResult.value = null
                    _errorMessage.value = e.message
                } finally {
                    _isLoading.value = false
                }
            } else {
                _errorMessage.value = "No internet connection. Showing saved data."
                loadSavedWeatherData()
            }
        }
    }

    fun updateLatitude(newValue: String) {
        _latitude.value = newValue
    }

    fun updateLongitude(newValue: String) {
        _longitude.value = newValue
    }

    fun updateLocationFields() {
        viewModelScope.launch {
            val location = locationUtils.getCurrentLocation()
            if (location != null) {
                _latitude.value = location.latitude.toString()
                _longitude.value = location.longitude.toString()
            } else {
                _errorMessage.value = "Unable to retrieve location."
            }
        }
    }

    fun updateErrorMessage(message: String?) {
        _errorMessage.value = message
    }

    fun searchPlace(query: String) {
        viewModelScope.launch {
            if (isNetworkAvailable()) {
                _isLoading.value = true
                _errorMessage.value = null

                try {
                    _placeSuggestions.value = repository.searchPlace(query)
                } catch (e: Exception) {
                    _errorMessage.value = e.message
                } finally {
                    _isLoading.value = false
                }
            } else {
                _errorMessage.value = "No internet connection. Try again later."
            }
        }
    }

    private fun loadSavedWeatherData() {
        val savedData = repository.loadWeatherData()
        if (savedData != null) {
            _weatherResult.value = savedData
        }
    }

    fun isNetworkAvailable(): Boolean {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val networkCapabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
