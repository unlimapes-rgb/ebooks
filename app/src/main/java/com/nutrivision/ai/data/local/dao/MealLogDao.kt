package com.nutrivision.ai.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nutrivision.ai.data.local.entity.MealLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MealLogDao {

    @Query("SELECT * FROM meal_logs ORDER BY timestampEpochSeconds DESC")
    fun observeAll(): Flow<List<MealLogEntity>>

    @Query("""
        SELECT * FROM meal_logs
        WHERE timestampEpochSeconds BETWEEN :startEpoch AND :endEpoch
        ORDER BY timestampEpochSeconds DESC
    """)
    fun observeBetween(startEpoch: Long, endEpoch: Long): Flow<List<MealLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: MealLogEntity): Long

    @Query("DELETE FROM meal_logs WHERE id = :id")
    suspend fun delete(id: Long)
}
