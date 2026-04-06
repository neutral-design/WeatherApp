package com.example.weatherapp.ui

import android.content.pm.PackageManager
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationSearching
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.example.weatherapp.navigation.WeatherTab
import com.example.weatherapp.viewmodel.WeatherViewModel

@Composable
fun MainScreen(
    viewModel: WeatherViewModel,
    navController: NavController,
    onTabChange: (WeatherTab) -> Unit
) {
    val latitude = viewModel.latitude.observeAsState("").value
    val longitude = viewModel.longitude.observeAsState("").value
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.12f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            SectionHero(
                icon = Icons.Default.Public,
                title = "Find a forecast",
                subtitle = "Search by coordinates or jump in with your current location.",
                accentBrush = Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.18f),
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                    )
                )
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                ),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    OutlinedTextField(
                        value = latitude,
                        onValueChange = { newValue ->
                            if (newValue.toFloatOrNull() != null || newValue.isEmpty()) {
                                viewModel.updateLatitude(newValue)
                            }
                        },
                        label = { Text("Latitude") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = longitude,
                        onValueChange = { newValue ->
                            if (newValue.toFloatOrNull() != null || newValue.isEmpty()) {
                                viewModel.updateLongitude(newValue)
                            }
                        },
                        label = { Text("Longitude") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )

                    Button(
                        onClick = {
                            if (
                                ContextCompat.checkSelfPermission(
                                    context,
                                    android.Manifest.permission.ACCESS_FINE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED
                            ) {
                                viewModel.updateLocationFields()
                            } else {
                                navController.navigate("location_permission")
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationSearching,
                            contentDescription = null,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text("Use my current location")
                    }

                    Button(
                        onClick = {
                            val lat = latitude.toFloatOrNull()
                            val lon = longitude.toFloatOrNull()

                            if (lat == null || lon == null) {
                                Toast.makeText(
                                    context,
                                    "Invalid coordinates. Please enter valid numbers.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else {
                                viewModel.fetchWeather(lat, lon)
                                onTabChange(WeatherTab.Weather)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Show forecast")
                    }
                }
            }
        }
    }
}
