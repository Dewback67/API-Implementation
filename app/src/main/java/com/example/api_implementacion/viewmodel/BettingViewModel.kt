package com.example.api_implementacion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.api_implementacion.data.repository.BettingRepository
import com.example.api_implementacion.model.MarginModel
import com.example.api_implementacion.model.MatchModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BettingUiState(
    val matches: List<MatchModel> = emptyList(),
    val margins: List<MarginModel> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val selectedLeague: String? = null,
    val selectedDate: String? = null,
    val selectedMatch: MatchModel? = null
)

class BettingViewModel(
    private val repository: BettingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BettingUiState())
    val uiState: StateFlow<BettingUiState> = _uiState.asStateFlow()

    init {
        loadPredictions()
        loadMargins()
    }

    fun loadPredictions(date: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getPredictions(date)
            result.fold(
                onSuccess = { matches ->
                    _uiState.update { it.copy(matches = matches, isLoading = false, selectedDate = date) }
                },
                onFailure = { error ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.localizedMessage ?: "Unknown error") }
                }
            )
        }
    }

    fun loadMargins() {
        viewModelScope.launch {
            val result = repository.getMargins()
            result.onSuccess { margins ->
                _uiState.update { it.copy(margins = margins) }
            }
        }
    }

    fun selectLeague(league: String?) {
        _uiState.update { it.copy(selectedLeague = league) }
    }

    fun selectMatch(match: MatchModel?) {
        _uiState.update { it.copy(selectedMatch = match) }
    }

    companion object {
        fun provideFactory(repository: BettingRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return BettingViewModel(repository) as T
                }
            }
    }
}
