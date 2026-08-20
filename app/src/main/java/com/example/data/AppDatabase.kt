package com.example.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [BmiEntity::class], version = 3, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bmiDao(): BmiDao
}
