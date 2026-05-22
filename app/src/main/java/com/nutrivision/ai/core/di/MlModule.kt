package com.nutrivision.ai.core.di

import android.content.Context
import com.nutrivision.ai.data.ml.FoodClassifier
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object MlModule {
    @Provides @Singleton
    fun provideFoodClassifier(@ApplicationContext ctx: Context): FoodClassifier =
        FoodClassifier(ctx)
}
