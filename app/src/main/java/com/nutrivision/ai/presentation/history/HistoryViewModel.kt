package com.nutrivision.ai.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrivision.ai.domain.model.MealLog
import com.nutrivision.ai.domain.repository.MealLogRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class DayBucket(val date: LocalDate, val meals: List<MealLog>) {
    val totalCalories: Int get() = meals.sumOf { it.totalNutrition.calories }
}

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val repo: MealLogRepository
) : ViewModel() {

    val state: StateFlow<List<DayBucket>> = repo.observeAll()
        .map { meals ->
            meals.groupBy { it.timestamp.toLocalDate() }
                .toSortedMap(compareByDescending { it })
                .map { (date, items) -> DayBucket(date, items) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun delete(mealId: Long) = viewModelScope.launch { repo.delete(mealId) }
}
