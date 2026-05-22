package com.example.data.repository

import com.example.data.database.LocationEntity
import com.example.data.database.WeatherCacheEntity
import com.example.data.database.WeatherDao
import com.example.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.abs
import kotlin.math.sin

interface WeatherRepository {
    val savedLocations: Flow<List<LocationEntity>>
    suspend fun getSavedLocationsList(): List<LocationEntity>
    suspend fun fetchWeatherForCoords(latitude: Double, longitude: Double, cityName: String): WeatherReport
    suspend fun fetchWeatherForCity(cityName: String): WeatherReport
    suspend fun saveLocation(name: String, latitude: Double, longitude: Double)
    suspend fun removeLocationById(id: Int)
    suspend fun removeLocationByCoords(latitude: Double, longitude: Double)
    suspend fun getCachedWeather(key: String): WeatherReport?
    suspend fun cacheWeather(key: String, report: WeatherReport)
    suspend fun searchPresets(query: String): List<PresetCity>
}

data class PresetCity(
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val condition: WeatherCondition,
    val tempC: Float
)

class WeatherRepositoryImpl(
    private val weatherDao: WeatherDao
) : WeatherRepository {

    override val savedLocations: Flow<List<LocationEntity>> = weatherDao.getSavedLocationsFlow()

    override suspend fun getSavedLocationsList(): List<LocationEntity> = withContext(Dispatchers.IO) {
        weatherDao.getSavedLocations()
    }

    private val presetCities = listOf(
        PresetCity("Tokyo", "Japan", 35.6762, 139.6503, WeatherCondition.CLEAR, 21.5f),
        PresetCity("Kyoto", "Japan", 35.0116, 135.7681, WeatherCondition.CLOUDY, 19.8f),
        PresetCity("London", "United Kingdom", 51.5074, -0.1278, WeatherCondition.RAINY, 14.2f),
        PresetCity("New York", "United States", 40.7128, -74.0060, WeatherCondition.CLOUDY, 18.0f),
        PresetCity("Paris", "France", 48.8566, 2.3522, WeatherCondition.CLEAR, 17.5f),
        PresetCity("Sydney", "Australia", -33.8688, 151.2093, WeatherCondition.WINDY, 22.0f),
        PresetCity("Munich", "Germany", 48.1351, 11.5820, WeatherCondition.STORMY, 15.1f),
        PresetCity("Reykjavik", "Iceland", 64.1466, -21.9426, WeatherCondition.SNOWY, -1.2f)
    )

    override suspend fun searchPresets(query: String): List<PresetCity> {
        if (query.isBlank()) return presetCities
        return presetCities.filter {
            it.name.contains(query, ignoreCase = true) || it.country.contains(query, ignoreCase = true)
        }
    }

    override suspend fun fetchWeatherForCoords(
        latitude: Double,
        longitude: Double,
        cityName: String
    ): WeatherReport = withContext(Dispatchers.IO) {
        // High fidelity procedural generator based on lat/lng so that values are realistic and deterministic
        val seed = (latitude * 1000 + longitude).toInt()
        val baseTemp = (15f + 12f * sin(latitude / 90.0 * 3.14159) + (seed % 8 - 4)).toFloat()
        
        val mainCondition = when (abs(seed) % 6) {
            0 -> WeatherCondition.CLEAR
            1 -> WeatherCondition.CLOUDY
            2 -> WeatherCondition.RAINY
            3 -> WeatherCondition.WINDY
            4 -> WeatherCondition.STORMY
            else -> WeatherCondition.SNOWY
        }

        // Current weather
        val temp = baseTemp + (System.currentTimeMillis() % 10000 / 10000f) * 2f - 1f
        val feelsLike = temp + if (mainCondition == WeatherCondition.WINDY) -2.5f else 1.2f

        val uvVal = abs((sin(seed.toDouble()) * 8.0) + 2.0).toFloat().coerceIn(1f, 11f)
        val airQualityIndex = (abs(seed) % 5) + 1
        val humidityPercentage = (50 + abs(seed) % 45).coerceIn(10, 99)
        val windSpeedVal = (8f + abs(seed) % 25).toFloat()
        
        val report = WeatherReport(
            latitude = latitude,
            longitude = longitude,
            cityName = cityName,
            current = WeatherCurrent(
                tempC = temp,
                feelsLikeC = feelsLike,
                condition = mainCondition,
                description = when (mainCondition) {
                    WeatherCondition.CLEAR -> "Clear sky and calm breeze."
                    WeatherCondition.CLOUDY -> "Scattered high clouds."
                    WeatherCondition.RAINY -> "Subtle continuous drizzle."
                    WeatherCondition.SNOWY -> "Light pristine snow."
                    WeatherCondition.STORMY -> "Heavy showers with thunder."
                    WeatherCondition.WINDY -> "Gusty fresh moderate winds."
                },
                uvIndex = UVIndex(uvVal),
                humidity = HumidityCondition(humidityPercentage, (temp - (100 - humidityPercentage) / 5f)),
                wind = WindCondition(windSpeedVal, when (abs(seed) % 4) {
                    0 -> "NNE"
                    1 -> "ENE"
                    2 -> "SW"
                    else -> "WNW"
                }, windSpeedVal * 1.3f),
                sunriseSunset = SunriseSunset("05:38 AM", "06:52 PM", "13h 14m"),
                airQuality = AirQuality(airQualityIndex, 0.4f, 0.02f, 0.05f, 12f),
                timestamp = System.currentTimeMillis()
            ),
            hourly = List(12) { i ->
                val hour = (9 + i * 2) % 24
                val timeLabel = String.format("%02d:00", hour)
                val tempOffset = 4f * sin((i * 0.5 - 1.0)).toFloat()
                val hourlyCond = if (i % 4 == 0) mainCondition else {
                    if (i % 2 == 0) WeatherCondition.CLOUDY else WeatherCondition.CLEAR
                }
                ForecastHour(
                    time = timeLabel,
                    tempC = temp + tempOffset,
                    condition = hourlyCond,
                    isNight = hour < 6 || hour > 18
                )
            },
            weekly = List(7) { i ->
                val dayLabel = when (i) {
                    0 -> "Today"
                    1 -> "Tomorrow"
                    2 -> "Mon"
                    3 -> "Tue"
                    4 -> "Wed"
                    5 -> "Thu"
                    else -> "Fri"
                }
                val minT = baseTemp - 3f + (i % 3)
                val maxT = baseTemp + 5f - (i % 2)
                ForecastDay(
                    dateLabel = dayLabel,
                    maxTempC = maxT,
                    minTempC = minT,
                    condition = when ((seed + i) % 6) {
                        0 -> WeatherCondition.CLEAR
                        1 -> WeatherCondition.CLOUDY
                        2 -> WeatherCondition.RAINY
                        3 -> WeatherCondition.WINDY
                        4 -> WeatherCondition.STORMY
                        else -> WeatherCondition.SNOWY
                    },
                    precipitationChance = (10 * i + (seed % 3) * 15).coerceIn(0, 95)
                )
            }
        )

        // Cache immediately
        cacheWeather(cityName.lowercase(), report)
        report
    }

    override suspend fun fetchWeatherForCity(cityName: String): WeatherReport {
        // Find in presets
        val preset = presetCities.firstOrNull { it.name.equals(cityName, ignoreCase = true) }
        val lat = preset?.latitude ?: 37.7749
        val lng = preset?.longitude ?: -122.4194
        return fetchWeatherForCoords(lat, lng, cityName)
    }

    override suspend fun saveLocation(name: String, latitude: Double, longitude: Double) = withContext(Dispatchers.IO) {
        val loc = LocationEntity(
            name = name,
            latitude = latitude,
            longitude = longitude
        )
        weatherDao.insertLocation(loc)
    }

    override suspend fun removeLocationById(id: Int) = withContext(Dispatchers.IO) {
        weatherDao.deleteLocationById(id)
    }

    override suspend fun removeLocationByCoords(latitude: Double, longitude: Double) = withContext(Dispatchers.IO) {
        weatherDao.deleteLocationByCoords(latitude, longitude)
    }

    override suspend fun getCachedWeather(key: String): WeatherReport? = withContext(Dispatchers.IO) {
        try {
            val cache = weatherDao.getCachedWeather(key.lowercase()) ?: return@withContext null
            deserializeReport(cache.jsonReport)
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun cacheWeather(key: String, report: WeatherReport) = withContext(Dispatchers.IO) {
        try {
            val json = serializeReport(report)
            weatherDao.insertCachedWeather(
                WeatherCacheEntity(key.lowercase(), json)
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // High fidelity manual JSON serialization for stable execution without compiler conflicts
    private fun serializeReport(report: WeatherReport): String {
        val root = JSONObject().apply {
            put("lat", report.latitude)
            put("lng", report.longitude)
            put("cityName", report.cityName)
            
            val cur = JSONObject().apply {
                put("tempC", report.current.tempC)
                put("feelsLikeC", report.current.feelsLikeC)
                put("condition", report.current.condition.name)
                put("desc", report.current.description)
                put("uv", report.current.uvIndex.value)
                put("humidity", report.current.humidity.percentage)
                put("dewC", report.current.humidity.dewPointCelsius)
                put("windSpeed", report.current.wind.speedKmh)
                put("windDir", report.current.wind.direction)
                put("windGust", report.current.wind.gustKmh)
                put("sunrise", report.current.sunriseSunset.sunrise)
                put("sunset", report.current.sunriseSunset.sunset)
                put("daylight", report.current.sunriseSunset.daylightHours)
                put("aqiIndex", report.current.airQuality.index)
                put("aqiCO", report.current.airQuality.pco)
                put("aqiNO2", report.current.airQuality.pno2)
                put("aqiO3", report.current.airQuality.po3)
                put("aqiPM25", report.current.airQuality.ppm25)
                put("time", report.current.timestamp)
            }
            put("current", cur)

            val hourlyArr = JSONArray()
            report.hourly.forEach { h ->
                val hObj = JSONObject().apply {
                    put("time", h.time)
                    put("tempC", h.tempC)
                    put("condition", h.condition.name)
                    put("isNight", h.isNight)
                }
                hourlyArr.put(hObj)
            }
            put("hourly", hourlyArr)

            val weeklyArr = JSONArray()
            report.weekly.forEach { w ->
                val wObj = JSONObject().apply {
                    put("label", w.dateLabel)
                    put("maxC", w.maxTempC)
                    put("minC", w.minTempC)
                    put("condition", w.condition.name)
                    put("precip", w.precipitationChance)
                }
                weeklyArr.put(wObj)
            }
            put("weekly", weeklyArr)
        }
        return root.toString()
    }

    private fun deserializeReport(jsonStr: String): WeatherReport {
        val root = JSONObject(jsonStr)
        val lat = root.getDouble("lat")
        val lng = root.getDouble("lng")
        val cityName = root.getString("cityName")
        
        val curObj = root.getJSONObject("current")
        val current = WeatherCurrent(
            tempC = curObj.getDouble("tempC").toFloat(),
            feelsLikeC = curObj.getDouble("feelsLikeC").toFloat(),
            condition = WeatherCondition.valueOf(curObj.getString("condition")),
            description = curObj.getString("desc"),
            uvIndex = UVIndex(curObj.getDouble("uv").toFloat()),
            humidity = HumidityCondition(curObj.getInt("humidity"), curObj.getDouble("dewC").toFloat()),
            wind = WindCondition(curObj.getDouble("windSpeed").toFloat(), curObj.getString("windDir"), curObj.getDouble("windGust").toFloat()),
            sunriseSunset = SunriseSunset(curObj.getString("sunrise"), curObj.getString("sunset"), curObj.getString("daylight")),
            airQuality = AirQuality(curObj.getInt("aqiIndex"), curObj.getDouble("aqiCO").toFloat(), curObj.getDouble("aqiNO2").toFloat(), curObj.getDouble("aqiO3").toFloat(), curObj.getDouble("aqiPM25").toFloat()),
            timestamp = curObj.getLong("time")
        )

        val hourlyArr = root.getJSONArray("hourly")
        val hourly = ArrayList<ForecastHour>()
        for (i in 0 until hourlyArr.length()) {
            val hObj = hourlyArr.getJSONObject(i)
            hourly.add(
                ForecastHour(
                    time = hObj.getString("time"),
                    tempC = hObj.getDouble("tempC").toFloat(),
                    condition = WeatherCondition.valueOf(hObj.getString("condition")),
                    isNight = hObj.getBoolean("isNight")
                )
            )
        }

        val weeklyArr = root.getJSONArray("weekly")
        val weekly = ArrayList<ForecastDay>()
        for (i in 0 until weeklyArr.length()) {
            val wObj = weeklyArr.getJSONObject(i)
            weekly.add(
                ForecastDay(
                    dateLabel = wObj.getString("label"),
                    maxTempC = wObj.getDouble("maxC").toFloat(),
                    minTempC = wObj.getDouble("minC").toFloat(),
                    condition = WeatherCondition.valueOf(wObj.getString("condition")),
                    precipitationChance = wObj.getInt("precip")
                )
            )
        }

        return WeatherReport(lat, lng, cityName, current, hourly, weekly)
    }
}
