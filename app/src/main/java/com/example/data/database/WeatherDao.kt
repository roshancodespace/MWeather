package com.example.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WeatherDao {
    @Query("SELECT * FROM saved_locations ORDER BY timestamp DESC")
    fun getSavedLocationsFlow(): Flow<List<LocationEntity>>

    @Query("SELECT * FROM saved_locations ORDER BY timestamp DESC")
    suspend fun getSavedLocations(): List<LocationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocation(location: LocationEntity)

    @Query("DELETE FROM saved_locations WHERE id = :id")
    suspend fun deleteLocationById(id: Int)

    @Query("DELETE FROM saved_locations WHERE latitude = :lat AND longitude = :lng")
    suspend fun deleteLocationByCoords(lat: Double, lng: Double)

    @Query("SELECT * FROM weather_cache WHERE `key` = :key LIMIT 1")
    suspend fun getCachedWeather(key: String): WeatherCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCachedWeather(cache: WeatherCacheEntity)

    @Query("DELETE FROM weather_cache WHERE `key` = :key")
    suspend fun deleteCachedWeather(key: String)
}
