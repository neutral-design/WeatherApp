package com.example.weatherapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Brightness2
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.weatherapp.model.ParsedWeatherData
import com.example.weatherapp.utils.WeatherFormatters
import com.example.weatherapp.utils.openMaps
import com.example.weatherapp.viewmodel.WeatherViewModel

@Composable
fun WeatherScreen(viewModel: WeatherViewModel) {
    val weatherResult by viewModel.weatherResult.observeAsState()
    val isLoading by viewModel.isLoading.observeAsState(false)
    val errorMessage by viewModel.errorMessage.observeAsState()
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
    ) {
        when {
            isLoading -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Fetching the latest forecast...",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            weatherResult?.weatherData?.isNotEmpty() == true -> {
                val result = weatherResult!!
                val current = result.weatherData.first()
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        errorMessage?.let { message ->
                            StatusBanner(message = message)
                        }
                    }

                    item {
                        ForecastHeroCard(
                            current = current,
                            source = result.source,
                            coordinates = result.coordinates,
                            onOpenMap = {
                                if (result.coordinates.size >= 2) {
                                    openMaps(context, result.coordinates[1], result.coordinates[0])
                                }
                            }
                        )
                    }

                    item {
                        ForecastSummaryRow(current = current)
                    }

                    item {
                        Text(
                            text = "Upcoming forecast",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    items(result.weatherData.take(12)) { data ->
                        WeatherItem(parsedData = data)
                    }
                }
            }

            else -> {
                EmptyWeatherState(errorMessage = errorMessage)
            }
        }
    }
}

@Composable
private fun StatusBanner(message: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.errorContainer)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = "Error",
            tint = MaterialTheme.colorScheme.onErrorContainer
        )
        Text(
            text = message,
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(start = 10.dp)
        )
    }
}

@Composable
private fun ForecastHeroCard(
    current: ParsedWeatherData,
    source: String,
    coordinates: List<Double>,
    onOpenMap: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        shape = RoundedCornerShape(28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = coordinates.size >= 2, onClick = onOpenMap)
                .padding(22.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Current snapshot",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${current.temperature?.let { Math.round(it) } ?: "--"}°",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = weatherLabel(current.weatherSymbol),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = current.formattedTime,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }

                WeatherSymbolBadge(symbolCode = current.weatherSymbol)
            }

            Spacer(modifier = Modifier.height(18.dp))

            if (coordinates.size >= 2) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "%.4f, %.4f".format(coordinates[1], coordinates[0]),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(start = 6.dp)
                    )
                }
            }

            Text(
                text = "Source: $source",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
private fun ForecastSummaryRow(current: ParsedWeatherData) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SummaryCard(
            modifier = Modifier.weight(1f),
            title = "Wind",
            value = "${current.windSpeed ?: "N/A"} m/s",
            icon = Icons.Default.Air
        )
        SummaryCard(
            modifier = Modifier.weight(1f),
            title = "Direction",
            value = "${current.windDirection ?: "--"}°",
            icon = Icons.Default.Navigation
        )
        SummaryCard(
            modifier = Modifier.weight(1f),
            title = "Clouds",
            value = "${current.cloudCoverage ?: 0}/8",
            icon = Icons.Default.Cloud
        )
    }
}

@Composable
private fun SummaryCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    icon: ImageVector
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 10.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
fun WeatherItem(parsedData: ParsedWeatherData) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
        ),
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            WeatherSymbolBadge(symbolCode = parsedData.weatherSymbol)

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = parsedData.formattedTime,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = weatherLabel(parsedData.weatherSymbol),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                MetricLine(
                    icon = Icons.Default.Thermostat,
                    value = "${parsedData.temperature ?: "N/A"}°"
                )
                MetricLine(
                    icon = Icons.Default.Air,
                    value = "${parsedData.windSpeed ?: "N/A"} m/s"
                )
                MetricLine(
                    icon = Icons.Default.Cloud,
                    value = "${parsedData.cloudCoverage ?: 0}/8"
                )
            }

            WindDirectionIcon(windDirection = parsedData.windDirection ?: 0)
        }
    }
}

@Composable
private fun MetricLine(icon: ImageVector, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(start = 6.dp)
        )
    }
}

@Composable
private fun EmptyWeatherState(errorMessage: String?) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.CloudQueue,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(42.dp)
            )
        }
        Text(
            text = "No forecast loaded yet",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 18.dp)
        )
        Text(
            text = errorMessage ?: "Search for a place or use your current location to load a forecast.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
private fun WeatherSymbolBadge(symbolCode: Int?) {
    val icon = weatherIcon(symbolCode)
    val background = weatherColor(symbolCode)

    Box(
        modifier = Modifier
            .size(68.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(background.copy(alpha = 0.18f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = weatherLabel(symbolCode),
            tint = background,
            modifier = Modifier.size(34.dp)
        )
    }
}

private fun weatherIcon(symbolCode: Int?): ImageVector {
    return when (symbolCode) {
        1, 2 -> Icons.Default.WbSunny
        3, 4 -> Icons.Default.CloudQueue
        5, 6, 7 -> Icons.Default.Cloud
        8, 9, 10 -> Icons.Default.Grain
        11 -> Icons.Default.Thunderstorm
        12, 13, 14, 15 -> Icons.Default.Grain
        else -> Icons.Default.CloudQueue
    }
}

private fun weatherColor(symbolCode: Int?): Color {
    return when (symbolCode) {
        1, 2 -> Color(0xFFF4A300)
        11 -> Color(0xFF5B5CE2)
        8, 9, 10, 12, 13, 14, 15 -> Color(0xFF2A6F97)
        else -> Color(0xFF5C6B8A)
    }
}

private fun weatherLabel(symbolCode: Int?): String {
    return when (symbolCode) {
        1 -> "Clear sky"
        2 -> "Nearly clear"
        3 -> "Variable clouds"
        4 -> "Halfclear"
        5 -> "Cloudy"
        6 -> "Overcast"
        7 -> "Fog"
        8, 9, 10 -> "Rain showers"
        11 -> "Thunder"
        12, 13, 14, 15 -> "Rain or snow"
        else -> "Forecast"
    }
}

@Composable
fun WindDirectionIcon(windDirection: Int, modifier: Modifier = Modifier) {
    val correctedAngle = (windDirection + 180) % 360

    Box(
        modifier = modifier.size(30.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Navigation,
            contentDescription = "Wind direction",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .size(22.dp)
                .rotate(correctedAngle.toFloat())
        )
    }
}
