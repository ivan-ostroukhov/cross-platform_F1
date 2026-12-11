package com.example.apex.presentation.viewmodels

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.apex.data.RaceRepository
import com.example.apex.data.storage.AppPreferencesStore
import com.example.apex.domain.RaceDetails
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class RaceDetailsUiState(
    val details: RaceDetails? = null,
    val isFavorite: Boolean = false,
    val isLoading: Boolean = false,
    val isOffline: Boolean = false,
    val notFound: Boolean = false,
    val isError: Boolean = false
)

class RaceDetailsViewModel(
    private val raceId: Int,
    private val repository: RaceRepository,
    private val preferencesStore: AppPreferencesStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        RaceDetailsUiState(
            isFavorite = raceId in preferencesStore.favoriteRaceIds.value,
            isLoading = true
        )
    )

    val uiState: StateFlow<RaceDetailsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesStore.favoriteRaceIds.collect { favorites ->
                _uiState.update { it.copy(isFavorite = raceId in favorites) }
            }
        }
        loadRace()
    }

    fun loadRace() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    isError = false,
                    notFound = false
                )
            }
            try {
                val result = repository.getRaceDetails(raceId)
                _uiState.update { state ->
                    if (result == null) {
                        state.copy(
                            details = null,
                            isLoading = false,
                            isOffline = false,
                            notFound = true,
                            isError = false
                        )
                    } else {
                        state.copy(
                            details = result.details,
                            isLoading = false,
                            isOffline = result.isFromCache,
                            notFound = false,
                            isError = false
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Throwable) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isError = true
                    )
                }
            }
        }
    }

    fun onToggleFavorite() {
        preferencesStore.toggleFavorite(raceId)
    }
}
