package com.example.api_implementacion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.api_implementacion.data.repository.BettingRepository
import com.example.api_implementacion.model.MarginModel
import com.example.api_implementacion.model.MatchModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BettingUiState(
    val matches: List<MatchModel> = emptyList(),
    val margins: List<MarginModel> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val selectedLeague: String? = null,
    val selectedDate: String? = null,
    val selectedMatch: MatchModel? = null,
    val favoriteIds: Set<Int> = emptySet()
)

@HiltViewModel
class BettingViewModel @Inject constructor(
    private val repository: BettingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BettingUiState())
    val uiState: StateFlow<BettingUiState> = _uiState.asStateFlow()

    init {
        loadPredictions()
        loadMargins()
        observeFavoriteIds()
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

    private fun observeFavoriteIds() {
        viewModelScope.launch {
            repository.observeFavoriteIds().collect { ids ->
                _uiState.update { it.copy(favoriteIds = ids) }
            }
        }
    }

    fun toggleFavorite(match: MatchModel) {
        viewModelScope.launch {
            val matchId = match.id.toIntOrNull() ?: return@launch
            if (_uiState.value.favoriteIds.contains(matchId)) {
                repository.removeFavorite(matchId)
            } else {
                repository.addFavorite(match)
            }
        }
    }

    fun selectLeague(league: String?) {
        _uiState.update { it.copy(selectedLeague = league) }
    }

    fun selectMatch(match: MatchModel?) {
        _uiState.update { it.copy(selectedMatch = match) }
    }
}
