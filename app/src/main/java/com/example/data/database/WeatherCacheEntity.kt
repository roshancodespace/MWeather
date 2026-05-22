package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "weather_cache")
data class WeatherCacheEntity(
    @PrimaryKey val key: String, // e.g. "gps" or city key like "tokyo"
    val jsonReport: String,
    val updatedTime: Long = System.currentTimeMillis()
)
