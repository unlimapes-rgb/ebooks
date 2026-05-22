package com.nutrivision.ai.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrivision.ai.domain.model.MealLog
import com.nutrivision.ai.domain.model.UserProfile
import com.nutrivision.ai.domain.repository.MealLogRepository
import com.nutrivision.ai.domain.repository.UserProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class HomeUiState(
    val profile: UserProfile = UserProfile(),
    val recentMeals: List<MealLog> = emptyList(),
    val todayMeals: List<MealLog> = emptyList()
) {
    val todayCalories: Int
        get() = todayMeals.sumOf { it.totalNutrition.calories }

    val calorieProgress: Float
        get() = if (profile.dailyCalorieGoal == 0) 0f
        else (todayCalories.toFloat() / profile.dailyCalorieGoal).coerceIn(0f, 1f)
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val profileRepo: UserProfileRepository,
    private val mealRepo: MealLogRepository
) : ViewModel() {

    val state: StateFlow<HomeUiState> = combine(
        profileRepo.observe(),
        mealRepo.observeAll(),
        mealRepo.observeForDate(LocalDate.now())
    ) { profile, all, today ->
        HomeUiState(
            profile = profile,
            recentMeals = all.take(5),
            todayMeals = today
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun logWater(ml: Int = 250) = viewModelScope.launch {
        profileRepo.addWaterMl(ml)
    }
}
