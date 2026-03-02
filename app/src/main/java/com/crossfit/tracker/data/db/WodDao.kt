package com.crossfit.tracker.data.db

import androidx.room.*
import com.crossfit.tracker.data.model.WodEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface WodDao {

    @Query("SELECT * FROM wod_entries ORDER BY date DESC")
    fun getAllWods(): Flow<List<WodEntry>>

    @Query("SELECT * FROM wod_entries WHERE date >= :startOfDay AND date < :endOfDay ORDER BY date DESC")
    fun getWodsForDay(startOfDay: Long, endOfDay: Long): Flow<List<WodEntry>>

    @Query("SELECT * FROM wod_entries WHERE id = :id")
    suspend fun getWodById(id: Long): WodEntry?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWod(wod: WodEntry): Long

    @Update
    suspend fun updateWod(wod: WodEntry)

    @Delete
    suspend fun deleteWod(wod: WodEntry)

    @Query("SELECT COUNT(*) FROM wod_entries")
    suspend fun getTotalWodCount(): Int
}
