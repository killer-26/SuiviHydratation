package com.example.data

import kotlinx.coroutines.flow.Flow

class HydrationRepository(private val hydrationDao: HydrationDao) {
    val allRecords: Flow<List<HydrationRecord>> = hydrationDao.getAllRecords()

    suspend fun addRecord(amountMl: Int) {
        hydrationDao.insertRecord(HydrationRecord(amountMl = amountMl))
    }

    suspend fun deleteRecord(record: HydrationRecord) {
        hydrationDao.deleteRecord(record)
    }

    suspend fun deleteRecordById(id: Int) {
        hydrationDao.deleteRecordById(id)
    }

    suspend fun resetAll() {
        hydrationDao.deleteAllRecords()
    }
}
