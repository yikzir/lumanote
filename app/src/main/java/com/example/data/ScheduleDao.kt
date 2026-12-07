package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ScheduleDao {
    @Query("SELECT * FROM schedules ORDER BY isPinned DESC, sortOrder ASC, createdAt DESC")
    fun getAllSchedules(): Flow<List<ScheduleEntity>>

    @Query("SELECT * FROM schedules WHERE dateIso = :dateIso ORDER BY isPinned DESC, sortOrder ASC, createdAt DESC")
    fun getSchedulesForDate(dateIso: String): Flow<List<ScheduleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchedule(item: ScheduleEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ScheduleEntity>)

    @Update
    suspend fun updateSchedule(item: ScheduleEntity)

    @Update
    suspend fun updateSchedules(items: List<ScheduleEntity>)

    @Query("DELETE FROM schedules WHERE id = :id")
    suspend fun deleteScheduleById(id: Long)

    @Query("DELETE FROM schedules WHERE id IN (:ids)")
    suspend fun deleteSchedulesByIds(ids: List<Long>)

    @Query("DELETE FROM schedules WHERE dateIso = :dateIso")
    suspend fun deleteAllForDate(dateIso: String)

    @Query("SELECT COALESCE(MIN(sortOrder), 0) FROM schedules WHERE dateIso = :dateIso")
    suspend fun minSortOrderForDate(dateIso: String): Int

    @Query("SELECT COUNT(*) FROM schedules")
    suspend fun countSchedules(): Int
}
