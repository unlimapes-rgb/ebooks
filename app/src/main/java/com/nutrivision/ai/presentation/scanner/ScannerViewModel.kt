package com.nutrivision.ai.presentation.scanner

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrivision.ai.data.repository.ScanSessionHolder
import com.nutrivision.ai.domain.usecase.DetectFoodUseCase
import com.nutrivision.ai.domain.util.AppResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ScannerUiState(
    val analyzing: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class ScannerViewModel @Inject constructor(
    private val detectFood: DetectFoodUseCase,
    private val session: ScanSessionHolder
) : ViewModel() {

    private val _state = MutableStateFlow(ScannerUiState())
    val state: StateFlow<ScannerUiState> = _state.asStateFlow()

    /**
     * Run the detector on the supplied bitmap and, on success, push the
     * results into the [ScanSessionHolder] so the Results screen can read
     * them. Calls [onSuccess] (typically the screen's navigate-to-results)
     * only when at least one item was detected.
     */
    fun analyze(bitmap: Bitmap, photoPath: String? = null, onSuccess: () -> Unit) {
        if (_state.value.analyzing) return
        _state.value = ScannerUiState(analyzing = true)
        viewModelScope.launch {
            when (val result = detectFood(bitmap)) {
                is AppResult.Success -> {
                    session.setDetection(result.data, photoPath)
                    _state.value = ScannerUiState(analyzing = false)
                    onSuccess()
                }
                is AppResult.Error -> {
                    _state.value = ScannerUiState(
                        analyzing = false,
                        errorMessage = result.message
                    )
                }
                AppResult.Loading -> Unit
            }
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(errorMessage = null)
    }
}
