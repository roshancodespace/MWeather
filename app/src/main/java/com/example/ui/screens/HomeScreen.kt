package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.LocationEntity
import com.example.data.model.ForecastDay
import com.example.data.model.ForecastHour
import com.example.data.model.WeatherCurrent
import com.example.data.model.WeatherReport
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.WeatherThemeColors
import com.example.ui.viewmodel.WeatherReportState
import com.example.ui.viewmodel.WeatherViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: WeatherViewModel,
    onNavigateToSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.weatherState.collectAsState()
    val isCelsius by viewModel.isCelsius.collectAsState()
    val savedLocations by viewModel.savedLocations.collectAsState()
    val currentLabel by viewModel.currentLocationLabel.collectAsState()
    val scrollState = rememberScrollState()

    val darkTheme = isSystemInDarkTheme()

    // Determine back color based on report state for top status bars
    val dynamicThemeCondition = (state as? WeatherReportState.Success)?.report?.current?.condition
    val defaultBg = MaterialTheme.colorScheme.background

    MyApplicationTheme(
        darkTheme = darkTheme,
        dynamicColor = false,
        weatherCondition = dynamicThemeCondition
    ) {
        val bgGradients = dynamicThemeCondition?.let {
            WeatherThemeColors.getBackgroundGradient(it, darkTheme)
        } ?: listOf(defaultBg, defaultBg)

        // Custom Pull-to-refresh state indicator
        var isRefreshing by remember { mutableStateOf(false) }
        LaunchedEffect(state) {
            isRefreshing = false
        }

        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(bgGradients))
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Background dynamic weather physics particles
            dynamicThemeCondition?.let {
                WeatherAtmosphere(it, bgGradients)
            }

            Column(modifier = Modifier.fillMaxSize()) {
                // Customized Minimalistic Action Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onNavigateToSearch,
                        modifier = Modifier.testTag("search_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search Locations",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = currentLabel.uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "MAY 22, 10:04 UTC",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                        )
                    }

                    Row {
                        // Favorite toggle
                        val isSaved = savedLocations.any { it.name.equals(currentLabel, ignoreCase = true) }
                        IconButton(
                            onClick = {
                                if (isSaved) {
                                    val match = savedLocations.firstOrNull { it.name.equals(currentLabel, ignoreCase = true) }
                                    if (match != null) {
                                        viewModel.unsaveLocation(match.id)
                                    }
                                } else {
                                    viewModel.saveCurrentLocationToFavorites()
                                }
                            },
                            modifier = Modifier.testTag("favorite_toggle")
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Filled.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favorite location toggle",
                                tint = if (isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
                            )
                        }

                        // Celsius Fahrenheit Unit Toggle
                        IconButton(
                            onClick = { viewModel.toggleTempUnit() },
                            modifier = Modifier.testTag("unit_toggle")
                        ) {
                            Text(
                                text = if (isCelsius) "°F" else "°C",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Main Scrollable Weather Details Layout
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    when (val reportVal = state) {
                        is WeatherReportState.Loading -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            }
                        }
                        is WeatherReportState.Success -> {
                            val r = reportVal.report
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(scrollState)
                                    .padding(horizontal = 20.dp, vertical = 8.dp)
                            ) {
                                // Oversized Temperature Card Block
                                Spacer(modifier = Modifier.height(24.dp))
                                TemperatureHero(
                                    current = r.current,
                                    isCelsius = isCelsius,
                                    modifier = Modifier.align(Alignment.CenterHorizontally)
                                )

                                Spacer(modifier = Modifier.height(40.dp))

                                // Hourly forecast
                                Text(
                                    text = "HOURLY TIMELINE",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                HourlyRow(hourlyList = r.hourly, isCelsius = isCelsius)

                                Spacer(modifier = Modifier.height(28.dp))

                                // Weekly Forecast Columns
                                Text(
                                    text = "7-DAY OUTLOOK",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                WeeklyLayout(weeklyList = r.weekly, isCelsius = isCelsius)

                                Spacer(modifier = Modifier.height(28.dp))

                                // Grid metrics cards
                                Text(
                                    text = "METROLOGY INDICES",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                TelemetryGrid(current = r.current, isCelsius = isCelsius)

                                Spacer(modifier = Modifier.height(48.dp))
                            }
                        }
                        is WeatherReportState.Error -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "Unable to read atmosphere status.",
                                    style = MaterialTheme.typography.headlineMedium,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = reportVal.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                                )
                                Spacer(modifier = Modifier.height(24.dp))
                                Button(
                                    onClick = { viewModel.refresh() },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                ) {
                                    Text("RETRY CONNECTION")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// 1. TemperatureHero - Asymmetric Expressive Typography & Flat Layout
@Composable
fun TemperatureHero(
    current: WeatherCurrent,
    isCelsius: Boolean,
    modifier: Modifier = Modifier
) {
    val tempRaw = if (isCelsius) current.tempC else (current.tempC * 9/5 + 32)
    val feelsRaw = if (isCelsius) current.feelsLikeC else (current.feelsLikeC * 9/5 + 32)
    val tempLabel = "${tempRaw.roundToInt()}°"
    val feelsLabel = "${feelsRaw.roundToInt()}°"

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            // Oversized giant temperature value
            Text(
                text = tempLabel,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 110.sp,
                    fontWeight = FontWeight.Light,
                    lineHeight = 110.sp
                ),
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Start,
                modifier = Modifier.alignByBaseline()
            )

            Spacer(modifier = Modifier.width(16.dp))

            // Architectural thin vertical divider
            Box(
                modifier = Modifier
                    .height(84.dp)
                    .width(1.dp)
                    .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.15f))
                    .alignByBaseline()
            )

            Spacer(modifier = Modifier.width(18.dp))

            // Atmospheric meta indicators
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start
                ) {
                    MinimalWeatherIcon(
                        condition = current.condition,
                        color = MaterialTheme.colorScheme.primary,
                        size = 32.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = current.condition.displayName.uppercase(),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "FEELS LIKE $feelsLabel".uppercase(),
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 0.5.sp
                    )
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = current.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                    lineHeight = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Flat sharp solid horizontal line separating hero
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f))
        )
    }
}

// 2. Hourly Timeline view - Clean Flat Line Separated Elements
@Composable
fun HourlyRow(
    hourlyList: List<ForecastHour>,
    isCelsius: Boolean,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        items(hourlyList.size) { index ->
            val h = hourlyList[index]
            val tempRaw = if (isCelsius) h.tempC else (h.tempC * 9/5 + 32)
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = h.time,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    MinimalWeatherIcon(
                        condition = h.condition,
                        color = MaterialTheme.colorScheme.primary,
                        size = 28.dp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "${tempRaw.roundToInt()}°",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                // Divider line between items instead of boxed borders
                if (index < hourlyList.size - 1) {
                    Box(
                        modifier = Modifier
                            .height(44.dp)
                            .width(1.dp)
                            .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f))
                    )
                }
            }
        }
    }
}

// 3. Weekly columns block - Pure Flat Layout with Continuous Spacing
@Composable
fun WeeklyLayout(
    weeklyList: List<ForecastDay>,
    isCelsius: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        weeklyList.forEachIndexed { index, w ->
            val minRaw = if (isCelsius) w.minTempC else (w.minTempC * 9/5 + 32)
            val maxRaw = if (isCelsius) w.maxTempC else (w.maxTempC * 9/5 + 32)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Day designation - bold minimalist text
                Text(
                    text = w.dateLabel.uppercase(),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.5.sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.width(96.dp)
                )

                // Condition Icon + Rain Probability (flat overlay)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start,
                    modifier = Modifier.weight(1f)
                ) {
                    MinimalWeatherIcon(
                        condition = w.condition,
                        color = MaterialTheme.colorScheme.primary,
                        size = 24.dp
                    )
                    if (w.precipitationChance > 15) {
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "${w.precipitationChance}%",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }

                // Extreme values clean text stack
                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.width(96.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${minRaw.roundToInt()}°",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = "${maxRaw.roundToInt()}°",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            if (index < weeklyList.size - 1) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f))
                )
            }
        }
    }
}

// 4. Telemetry indices grid - Instrument Grid-Lines Aesthetic
@Composable
fun TelemetryGrid(
    current: WeatherCurrent,
    isCelsius: Boolean,
    modifier: Modifier = Modifier
) {
    val feelsTemp = if (isCelsius) current.feelsLikeC else (current.feelsLikeC * 9/5 + 32)

    val row1 = listOf(
        TelemetryConfig("AQ INDEX", current.airQuality.status.uppercase(), current.airQuality.shortStatus.uppercase()),
        TelemetryConfig("UV INDEX", "${current.uvIndex.value}", current.uvIndex.level.uppercase())
    )
    val row2 = listOf(
        TelemetryConfig("WIND SPEED", "${current.wind.speedKmh.roundToInt()} KM/H", "DIR: ${current.wind.direction} · GUST: ${current.wind.gustKmh.roundToInt()}"),
        TelemetryConfig("HUMIDITY", "${current.humidity.percentage}%", "DEW POINT: ${current.humidity.dewPointCelsius.roundToInt()}°C")
    )
    val row3 = listOf(
        TelemetryConfig("SOLAR COORDS", current.sunriseSunset.sunrise, "SUNSET: " + current.sunriseSunset.sunset),
        TelemetryConfig("THERMAL", "${feelsTemp.roundToInt()}°", "FEELS LIKE TEMPERATURE")
    )

    val matrixGrid = listOf(row1, row2, row3)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.Top
    ) {
        matrixGrid.forEachIndexed { rowIndex, rowData ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                rowData.forEachIndexed { itemIndex, item ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 14.dp, horizontal = 8.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = item.value,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Light,
                                fontSize = 28.sp
                            ),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.meta,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                            lineHeight = 12.sp
                        )
                    }

                    // Vertical border between row items
                    if (itemIndex < rowData.size - 1) {
                        Box(
                            modifier = Modifier
                                .height(72.dp)
                                .width(1.dp)
                                .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f))
                        )
                    }
                }
            }

            // Horizontal border between rows
            if (rowIndex < matrixGrid.size - 1) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f))
                )
            }
        }
    }
}

private data class TelemetryConfig(
    val label: String,
    val value: String,
    val meta: String
)
