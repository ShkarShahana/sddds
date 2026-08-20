package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bmi_history")
data class BmiEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val weight: Double, // in kg
    val height: Double, // in cm
    val bmi: Double,
    val isMetric: Boolean,
    val isMale: Boolean = true,
    val age: Int = 25,
    val bmr: Double = 0.0,
    val tdee: Double = 0.0,
    val timestamp: Long = System.currentTimeMillis()
)
