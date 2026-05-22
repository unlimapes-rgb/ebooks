package com.nutrivision.ai.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.nutrivision.ai.domain.model.ActivityLevel
import com.nutrivision.ai.domain.model.Sex
import com.nutrivision.ai.domain.model.UserProfile
import com.nutrivision.ai.domain.repository.UserProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

private val Context.profileStore by preferencesDataStore("user_profile")

class UserProfileRepositoryImpl @Inject constructor(
    private val context: Context
) : UserProfileRepository {

    private object Keys {
        val name = stringPreferencesKey("name")
        val height = intPreferencesKey("height_cm")
        val weight = floatPreferencesKey("weight_kg")
        val age = intPreferencesKey("age")
        val sex = stringPreferencesKey("sex")
        val activity = stringPreferencesKey("activity_level")
        val calorieGoal = intPreferencesKey("calorie_goal")
        val waterGoal = intPreferencesKey("water_goal")
        val waterTodayMl = intPreferencesKey("water_today_ml")
        val diet = stringSetPreferencesKey("dietary_prefs")
    }

    override fun observe(): Flow<UserProfile> = context.profileStore.data.map { p ->
        UserProfile(
            displayName = p[Keys.name] ?: "Friend",
            heightCm = p[Keys.height] ?: 170,
            weightKg = p[Keys.weight] ?: 70f,
            ageYears = p[Keys.age] ?: 28,
            sex = runCatching { Sex.valueOf(p[Keys.sex] ?: Sex.UNSPECIFIED.name) }
                .getOrDefault(Sex.UNSPECIFIED),
            activityLevel = runCatching {
                ActivityLevel.valueOf(p[Keys.activity] ?: ActivityLevel.MODERATE.name)
            }.getOrDefault(ActivityLevel.MODERATE),
            dailyCalorieGoal = p[Keys.calorieGoal] ?: 2000,
            dailyWaterMl = p[Keys.waterGoal] ?: 2000,
            dietaryPreferences = p[Keys.diet] ?: emptySet()
        )
    }

    override suspend fun update(profile: UserProfile) {
        context.profileStore.edit { p ->
            p[Keys.name] = profile.displayName
            p[Keys.height] = profile.heightCm
            p[Keys.weight] = profile.weightKg
            p[Keys.age] = profile.ageYears
            p[Keys.sex] = profile.sex.name
            p[Keys.activity] = profile.activityLevel.name
            p[Keys.calorieGoal] = profile.dailyCalorieGoal
            p[Keys.waterGoal] = profile.dailyWaterMl
            p[Keys.diet] = profile.dietaryPreferences
        }
    }

    override suspend fun addWaterMl(amount: Int) {
        context.profileStore.edit { p ->
            val current = p[Keys.waterTodayMl] ?: 0
            p[Keys.waterTodayMl] = (current + amount).coerceAtLeast(0)
        }
    }

    override suspend fun resetDailyCounters() {
        context.profileStore.edit { p -> p[Keys.waterTodayMl] = 0 }
    }
}
