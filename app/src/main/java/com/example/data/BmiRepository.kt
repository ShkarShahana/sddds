package com.example.data

import kotlinx.coroutines.flow.Flow

class BmiRepository(private val bmiDao: BmiDao) {
    val allHistory: Flow<List<BmiEntity>> = bmiDao.getAllHistory()

    suspend fun insert(bmi: BmiEntity) = bmiDao.insertBmi(bmi)

    suspend fun deleteById(id: Int) = bmiDao.deleteBmiById(id)
}
