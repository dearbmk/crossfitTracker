package com.crossfit.tracker.data.repository

import com.crossfit.tracker.data.db.WodDao
import com.crossfit.tracker.data.model.WodEntry
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class WodRepository(private val wodDao: WodDao) {

    fun getAllWods(): Flow<List<WodEntry>> = wodDao.getAllWods()

    fun getTodayWods(): Flow<List<WodEntry>> {
        val calendar = Calendar.getInstance()
        calendar[Calendar.HOUR_OF_DAY] = 0
        calendar[Calendar.MINUTE] = 0
        calendar[Calendar.SECOND] = 0
        calendar[Calendar.MILLISECOND] = 0
        val startOfDay = calendar.timeInMillis

        calendar[Calendar.HOUR_OF_DAY] = 23
        calendar[Calendar.MINUTE] = 59
        calendar[Calendar.SECOND] = 59
        calendar[Calendar.MILLISECOND] = 999
        val endOfDay = calendar.timeInMillis

        return wodDao.getWodsForDay(startOfDay, endOfDay)
    }

    suspend fun insertWod(wod: WodEntry): Long = wodDao.insertWod(wod)

    suspend fun deleteWod(wod: WodEntry) = wodDao.deleteWod(wod)
}
