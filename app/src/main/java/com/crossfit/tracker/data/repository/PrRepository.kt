package com.crossfit.tracker.data.repository

import com.crossfit.tracker.data.db.PrDao
import com.crossfit.tracker.data.model.PersonalRecord
import kotlinx.coroutines.flow.Flow

class PrRepository(private val prDao: PrDao) {

    fun getAllPrs(): Flow<List<PersonalRecord>> = prDao.getAllPrs()

    fun getPrsByExercise(name: String): Flow<List<PersonalRecord>> =
        prDao.getPrsByExercise(name)

    fun getDistinctExercises(): Flow<List<String>> = prDao.getDistinctExercises()

    suspend fun getBestPr(name: String): PersonalRecord? = prDao.getBestPr(name)

    suspend fun insertPr(pr: PersonalRecord): Long = prDao.insertPr(pr)

    suspend fun updatePr(pr: PersonalRecord) = prDao.updatePr(pr)

    suspend fun deletePr(pr: PersonalRecord) = prDao.deletePr(pr)
}
