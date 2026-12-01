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
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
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
    val favoriteIds: Set<Int> = emptySet(),
    val isRefreshing: Boolean = false,
    val lastUpdate: Long? = null,
    val softError: String? = null
)

@HiltViewModel
class BettingViewModel @Inject constructor(
    private val repository: BettingRepository
) : ViewModel() {

    private val _isRefreshing = MutableStateFlow(false)
    private val _errorMessage = MutableStateFlow<String?>(null)
    private val _softError = MutableStateFlow<String?>(null)
    private val _selectedLeague = MutableStateFlow<String?>(null)
    private val _selectedDate = MutableStateFlow<String?>(null)
    private val _selectedMatch = MutableStateFlow<MatchModel?>(null)

    val uiState: StateFlow<BettingUiState> = combine(
        repository.observeMatches(),
        repository.observeMargins(),
        repository.observeFavoriteIds(),
        repository.observeLastUpdate(),
        _isRefreshing,
        _errorMessage,
        _softError,
        _selectedLeague,
        _selectedDate,
        _selectedMatch
    ) { flows ->
        @Suppress("UNCHECKED_CAST")
        val matches = flows[0] as List<MatchModel>
        @Suppress("UNCHECKED_CAST")
        val margins = flows[1] as List<MarginModel>
        @Suppress("UNCHECKED_CAST")
        val favoriteIds = flows[2] as Set<Int>
        val lastUpdate = flows[3] as Long?
        val isRefreshing = flows[4] as Boolean
        val errorMessage = flows[5] as String?
        val softError = flows[6] as String?
        val selectedLeague = flows[7] as String?
        val selectedDate = flows[8] as String?
        val selectedMatch = flows[9] as MatchModel?

        BettingUiState(
            matches = matches,
            margins = margins,
            favoriteIds = favoriteIds,
            isLoading = matches.isEmpty() && isRefreshing,
            errorMessage = if (matches.isEmpty()) errorMessage else null,
            softError = if (matches.isNotEmpty()) errorMessage ?: softError else null,
            isRefreshing = isRefreshing,
            lastUpdate = lastUpdate,
            selectedLeague = selectedLeague,
            selectedDate = selectedDate,
            selectedMatch = selectedMatch
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BettingUiState(isLoading = true)
    )

    init {
        initializeData()
    }

    private fun initializeData() {
        viewModelScope.launch {
            val hasCache = repository.hasCachedMatches()
            if (hasCache) {
                refreshMatches(force = false)
            } else {
                refreshMatches(force = true)
            }
            refreshMargins(force = false)
        }
    }

    fun refreshMatches(force: Boolean = false) {
        viewModelScope.launch {
            _isRefreshing.value = true
            _errorMessage.value = null
            _softError.value = null

            val result = repository.refreshMatches(force)
            result.fold(
                onSuccess = {
                    _isRefreshing.value = false
                },
                onFailure = { error ->
                    _isRefreshing.value = false
                    val msg = error.localizedMessage ?: "Error al actualizar partidos"
                    _errorMessage.value = msg
                    _softError.value = "Sin conexión: mostrando datos guardados"
                }
            )
        }
    }

    fun refreshMargins(force: Boolean = false) {
        viewModelScope.launch {
            repository.refreshMargins(force)
        }
    }

    fun toggleFavorite(match: MatchModel) {
        viewModelScope.launch {
            val matchId = match.id.toIntOrNull() ?: return@launch
            if (uiState.value.favoriteIds.contains(matchId)) {
                repository.removeFavorite(matchId)
            } else {
                repository.addFavorite(match)
            }
        }
    }

    fun selectLeague(league: String?) {
        _selectedLeague.value = league
    }

    fun selectMatch(match: MatchModel?) {
        _selectedMatch.value = match
    }
}
