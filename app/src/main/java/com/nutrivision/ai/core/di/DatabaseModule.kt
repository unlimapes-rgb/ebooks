package com.nutrivision.ai.core.di

import android.content.Context
import androidx.room.Room
import com.nutrivision.ai.data.local.NutriVisionDatabase
import com.nutrivision.ai.data.local.dao.ChatMessageDao
import com.nutrivision.ai.data.local.dao.MealLogDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides @Singleton
    fun provideDatabase(@ApplicationContext ctx: Context): NutriVisionDatabase =
        Room.databaseBuilder(ctx, NutriVisionDatabase::class.java, "nutrivision.db")
            .fallbackToDestructiveMigration() // OK for v1 - replace with real migrations later
            .build()

    @Provides fun provideMealLogDao(db: NutriVisionDatabase): MealLogDao = db.mealLogDao()
    @Provides fun provideChatMessageDao(db: NutriVisionDatabase): ChatMessageDao = db.chatMessageDao()
}
