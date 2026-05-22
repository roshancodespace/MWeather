package com.example.data.model

enum class WeatherCondition(val displayName: String, val systemIcon: String) {
    CLEAR("Clear", "wb_sunny"),
    CLOUDY("Cloudy", "filter_drama"),
    RAINY("Rainy", "umbrella"),
    SNOWY("Snowy", "ac_unit"),
    STORMY("Storm", "thunderstorm"),
    WINDY("Windy", "air")
}

data class AirQuality(
    val index: Int, // 1 to 5
    val pco: Float, // CO
    val pno2: Float, // NO2
    val po3: Float, // O3
    val ppm25: Float // PM2.5
) {
    val status: String
        get() = when (index) {
            1 -> "Excellent"
            2 -> "Good"
            3 -> "Moderate"
            4 -> "Poor"
            5 -> "Unhealthy"
            else -> "Moderate"
        }
    
    val shortStatus: String
        get() = when (index) {
            1 -> "AQI 1 · Clean"
            2 -> "AQI 2 · Fair"
            3 -> "AQI 3 · Moderate"
            4 -> "AQI 4 · Poor"
            5 -> "AQI 5 · Unhealthy"
            else -> "Moderate"
        }
}

data class UVIndex(
    val value: Float
) {
    val level: String
        get() = when {
            value < 3 -> "Low"
            value < 6 -> "Moderate"
            value < 8 -> "High"
            value < 11 -> "Very High"
            else -> "Extreme"
        }
    
    val description: String
        get() = when {
            value < 3 -> "Minimal risk of harm."
            value < 6 -> "Shielding recommended."
            value < 8 -> "Protection needed."
            value < 11 -> "Take extra precautions."
            else -> "Avoid outdoors if possible."
        }
}

data class SunriseSunset(
    val sunrise: String, // e.g. "05:42 AM"
    val sunset: String,  // e.g. "06:48 PM"
    val daylightHours: String // e.g. "13h 6m"
)

data class WindCondition(
    val speedKmh: Float,
    val direction: String, // e.g. "NNE"
    val gustKmh: Float
)

data class HumidityCondition(
    val percentage: Int,
    val dewPointCelsius: Float
)

data class WeatherCurrent(
    val tempC: Float,
    val feelsLikeC: Float,
    val condition: WeatherCondition,
    val description: String,
    val uvIndex: UVIndex,
    val humidity: HumidityCondition,
    val wind: WindCondition,
    val sunriseSunset: SunriseSunset,
    val airQuality: AirQuality,
    val timestamp: Long
)

data class ForecastHour(
    val time: String, // e.g. "09:00" or "9 AM"
    val tempC: Float,
    val condition: WeatherCondition,
    val isNight: Boolean
)

data class ForecastDay(
    val dateLabel: String, // e.g. "Mon" or "Tomorrow"
    val maxTempC: Float,
    val minTempC: Float,
    val condition: WeatherCondition,
    val precipitationChance: Int // 0 to 100
)

data class WeatherReport(
    val latitude: Double,
    val longitude: Double,
    val cityName: String,
    val current: WeatherCurrent,
    val hourly: List<ForecastHour>,
    val weekly: List<ForecastDay>
)
