package com.nutrivision.ai.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.nutrivision.ai.data.local.dao.ChatMessageDao
import com.nutrivision.ai.data.local.dao.MealLogDao
import com.nutrivision.ai.data.local.entity.ChatMessageEntity
import com.nutrivision.ai.data.local.entity.MealLogEntity

@Database(
    entities = [MealLogEntity::class, ChatMessageEntity::class],
    version = 1,
    exportSchema = false
)
abstract class NutriVisionDatabase : RoomDatabase() {
    abstract fun mealLogDao(): MealLogDao
    abstract fun chatMessageDao(): ChatMessageDao
}
