package com.nutrivision.ai.presentation.recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrivision.ai.data.repository.ScanSessionHolder
import com.nutrivision.ai.domain.model.Recipe
import com.nutrivision.ai.domain.usecase.GenerateRecipesUseCase
import com.nutrivision.ai.domain.util.AppResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RecipesUiState(
    val ingredients: List<String> = emptyList(),
    val recipes: List<Recipe> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class RecipesViewModel @Inject constructor(
    private val generate: GenerateRecipesUseCase,
    private val session: ScanSessionHolder
) : ViewModel() {

    private val _state = MutableStateFlow(
        RecipesUiState(
            ingredients = session.items.value.map { it.name },
            recipes = session.recipes.value
        )
    )
    val state: StateFlow<RecipesUiState> = _state.asStateFlow()

    init {
        // Auto-fetch recipes if we have ingredients but no cached recipes yet.
        if (_state.value.ingredients.isNotEmpty() && _state.value.recipes.isEmpty()) {
            fetch()
        }
    }

    fun fetch() {
        val ingredients = _state.value.ingredients
        if (ingredients.isEmpty()) return
        _state.value = _state.value.copy(loading = true, error = null)
        viewModelScope.launch {
            when (val result = generate(ingredients)) {
                is AppResult.Success -> {
                    session.setRecipes(result.data)
                    _state.value = _state.value.copy(
                        loading = false,
                        recipes = result.data
                    )
                }
                is AppResult.Error -> {
                    _state.value = _state.value.copy(
                        loading = false,
                        error = result.message
                    )
                }
                AppResult.Loading -> Unit
            }
        }
    }

    fun setManualIngredients(text: String) {
        val list = text.split(",", "\n").map { it.trim() }.filter { it.isNotEmpty() }
        _state.value = _state.value.copy(ingredients = list)
    }
}
