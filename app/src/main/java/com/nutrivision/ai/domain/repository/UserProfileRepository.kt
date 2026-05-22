package com.nutrivision.ai.domain.repository

import com.nutrivision.ai.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface UserProfileRepository {
    fun observe(): Flow<UserProfile>
    suspend fun update(profile: UserProfile)
    suspend fun addWaterMl(amount: Int)
    suspend fun resetDailyCounters()
}
