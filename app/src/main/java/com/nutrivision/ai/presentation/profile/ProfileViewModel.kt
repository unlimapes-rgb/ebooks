package com.nutrivision.ai.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrivision.ai.domain.model.UserProfile
import com.nutrivision.ai.domain.repository.UserProfileRepository
import com.nutrivision.ai.domain.usecase.CalorieGoalUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repo: UserProfileRepository,
    private val calorieGoal: CalorieGoalUseCase
) : ViewModel() {

    val profile: StateFlow<UserProfile> = repo.observe()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserProfile())

    fun update(p: UserProfile) = viewModelScope.launch {
        // Recompute the calorie goal whenever the user changes their stats.
        repo.update(p.copy(dailyCalorieGoal = calorieGoal(p)))
    }
}
