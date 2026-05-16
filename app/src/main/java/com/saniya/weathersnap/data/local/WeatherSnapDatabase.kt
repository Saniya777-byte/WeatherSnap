package com.saniya.weathersnap.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.saniya.weathersnap.data.local.dao.ReportDao
import com.saniya.weathersnap.data.local.entity.ReportEntity

@Database(entities = [ReportEntity::class], version = 1, exportSchema = false)
abstract class WeatherSnapDatabase : RoomDatabase() {
    abstract fun reportDao(): ReportDao
}
