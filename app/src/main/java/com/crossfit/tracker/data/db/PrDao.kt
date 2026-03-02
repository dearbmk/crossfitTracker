package com.crossfit.tracker.data.db

import androidx.room.*
import com.crossfit.tracker.data.model.PersonalRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface PrDao {

    @Query("SELECT * FROM personal_records ORDER BY date DESC")
    fun getAllPrs(): Flow<List<PersonalRecord>>

    @Query("SELECT * FROM personal_records WHERE exerciseName = :name ORDER BY weight DESC, date DESC")
    fun getPrsByExercise(name: String): Flow<List<PersonalRecord>>

    @Query("SELECT * FROM personal_records WHERE exerciseName = :name ORDER BY weight DESC LIMIT 1")
    suspend fun getBestPr(name: String): PersonalRecord?

    @Query("SELECT DISTINCT exerciseName FROM personal_records ORDER BY exerciseName ASC")
    fun getDistinctExercises(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPr(pr: PersonalRecord): Long

    @Update
    suspend fun updatePr(pr: PersonalRecord)

    @Delete
    suspend fun deletePr(pr: PersonalRecord)
}
