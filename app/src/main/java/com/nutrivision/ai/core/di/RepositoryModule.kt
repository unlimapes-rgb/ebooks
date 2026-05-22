package com.nutrivision.ai.core.di

import android.content.Context
import com.nutrivision.ai.data.repository.ChatRepositoryImpl
import com.nutrivision.ai.data.repository.FoodDetectionRepositoryImpl
import com.nutrivision.ai.data.repository.MealLogRepositoryImpl
import com.nutrivision.ai.data.repository.RecipeRepositoryImpl
import com.nutrivision.ai.data.repository.UserProfileRepositoryImpl
import com.nutrivision.ai.domain.repository.ChatRepository
import com.nutrivision.ai.domain.repository.FoodDetectionRepository
import com.nutrivision.ai.domain.repository.MealLogRepository
import com.nutrivision.ai.domain.repository.RecipeRepository
import com.nutrivision.ai.domain.repository.UserProfileRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryBindingModule {

    @Binds @Singleton
    abstract fun bindFoodDetection(impl: FoodDetectionRepositoryImpl): FoodDetectionRepository

    @Binds @Singleton
    abstract fun bindRecipeRepo(impl: RecipeRepositoryImpl): RecipeRepository

    @Binds @Singleton
    abstract fun bindMealLogRepo(impl: MealLogRepositoryImpl): MealLogRepository

    @Binds @Singleton
    abstract fun bindChatRepo(impl: ChatRepositoryImpl): ChatRepository
}

/**
 * UserProfileRepositoryImpl needs a Context, so we can't @Binds it directly -
 * it's provided here.
 */
@Module
@InstallIn(SingletonComponent::class)
object UserProfileModule {
    @Provides @Singleton
    fun provideUserProfileRepo(@ApplicationContext ctx: Context): UserProfileRepository =
        UserProfileRepositoryImpl(ctx)
}
