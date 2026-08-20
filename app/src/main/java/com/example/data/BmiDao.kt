package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BmiDao {
    @Query("SELECT * FROM bmi_history ORDER BY timestamp DESC")
    fun getAllHistory(): Flow<List<BmiEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBmi(bmi: BmiEntity)

    @Query("DELETE FROM bmi_history WHERE id = :id")
    suspend fun deleteBmiById(id: Int)
}
