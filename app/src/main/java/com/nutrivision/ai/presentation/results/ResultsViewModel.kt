package com.nutrivision.ai.presentation.results

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrivision.ai.data.repository.ScanSessionHolder
import com.nutrivision.ai.domain.model.FoodItem
import com.nutrivision.ai.domain.model.MealLog
import com.nutrivision.ai.domain.usecase.SaveMealUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import javax.inject.Inject

data class ResultsUiState(
    val items: List<FoodItem> = emptyList(),
    val photoPath: String? = null,
    val saved: Boolean = false
)

@HiltViewModel
class ResultsViewModel @Inject constructor(
    private val session: ScanSessionHolder,
    private val saveMeal: SaveMealUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(
        ResultsUiState(
            items = session.items.value,
            photoPath = session.photoPath.value
        )
    )
    val state: StateFlow<ResultsUiState> = _state.asStateFlow()

    fun save() = viewModelScope.launch {
        val items = _state.value.items
        if (items.isEmpty()) return@launch
        val log = MealLog(
            timestamp = LocalDateTime.now(),
            photoPath = _state.value.photoPath,
            items = items
        )
        saveMeal(log)
        _state.value = _state.value.copy(saved = true)
    }
}
