package com.example.apex.presentation.viewmodels

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.apex.data.RaceRepository
import com.example.apex.data.storage.AppPreferencesStore
import com.example.apex.domain.Race
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class RaceListUiState(
    val races: List<Race> = emptyList(),
    val filteredRaces: List<Race> = emptyList(),
    val favoriteRaceIds: Set<Int> = emptySet(),
    val showFavoritesOnly: Boolean = false,
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val isPagingLoading: Boolean = false,
    val isOffline: Boolean = false,
    val isError: Boolean = false,
    val endReached: Boolean = false
)

class RaceListViewModel(
    private val repository: RaceRepository,
    private val preferencesStore: AppPreferencesStore
) : ViewModel() {

    private val pageSize = 10
    private var currentOffset = 0

    private val _uiState = MutableStateFlow(
        RaceListUiState(
            favoriteRaceIds = preferencesStore.favoriteRaceIds.value,
            isLoading = true
        )
    )

    val uiState: StateFlow<RaceListUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesStore.favoriteRaceIds.collect { favorites ->
                _uiState.update { state ->
                    state.copy(
                        favoriteRaceIds = favorites,
                        filteredRaces = filterRaces(
                            races = state.races,
                            query = state.searchQuery,
                            showFavoritesOnly = state.showFavoritesOnly,
                            favoriteIds = favorites
                        )
                    )
                }
            }
        }
        loadInitialRaces()
    }

    fun loadInitialRaces() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    isError = false
                )
            }
            try {
                currentOffset = 0
                val page = repository.getRaces(limit = pageSize, offset = currentOffset)
                currentOffset += page.races.size

                _uiState.update { state ->
                    state.copy(
                        races = page.races,
                        filteredRaces = filterRaces(
                            races = page.races,
                            query = state.searchQuery,
                            showFavoritesOnly = state.showFavoritesOnly,
                            favoriteIds = state.favoriteRaceIds
                        ),
                        isLoading = false,
                        isOffline = page.isFromCache,
                        isError = false,
                        endReached = page.endReached
                    )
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

    fun loadNextPage() {
        val state = _uiState.value
        if (state.isLoading || state.isPagingLoading || state.endReached || state.isError || state.isOffline) {
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isPagingLoading = true) }
            try {
                val page = repository.getRaces(limit = pageSize, offset = currentOffset)
                currentOffset += page.races.size

                _uiState.update { current ->
                    val existingIds = current.races.mapTo(HashSet()) { it.id }
                    val uniqueNew = page.races.filter { it.id !in existingIds }
                    val totalRaces = current.races + uniqueNew
                    current.copy(
                        races = totalRaces,
                        filteredRaces = filterRaces(
                            races = totalRaces,
                            query = current.searchQuery,
                            showFavoritesOnly = current.showFavoritesOnly,
                            favoriteIds = current.favoriteRaceIds
                        ),
                        isPagingLoading = false,
                        endReached = page.endReached
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Throwable) {
                _uiState.update { it.copy(isPagingLoading = false) }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { state ->
            state.copy(
                searchQuery = query,
                filteredRaces = filterRaces(
                    races = state.races,
                    query = query,
                    showFavoritesOnly = state.showFavoritesOnly,
                    favoriteIds = state.favoriteRaceIds
                )
            )
        }
    }

    fun onShowFavoritesOnlyChange(showFavoritesOnly: Boolean) {
        _uiState.update { state ->
            state.copy(
                showFavoritesOnly = showFavoritesOnly,
                filteredRaces = filterRaces(
                    races = state.races,
                    query = state.searchQuery,
                    showFavoritesOnly = showFavoritesOnly,
                    favoriteIds = state.favoriteRaceIds
                )
            )
        }
    }

    fun onToggleFavorite(raceId: Int) {
        preferencesStore.toggleFavorite(raceId)
    }

    private fun filterRaces(
        races: List<Race>,
        query: String,
        showFavoritesOnly: Boolean,
        favoriteIds: Set<Int>
    ): List<Race> {
        val base = if (showFavoritesOnly) {
            races.filter { it.id in favoriteIds }
        } else {
            races
        }
        if (query.isBlank()) return base
        return base.filter { race ->
            race.name.contains(query, ignoreCase = true) ||
                race.circuitName.contains(query, ignoreCase = true) ||
                race.country.contains(query, ignoreCase = true) ||
                race.city.contains(query, ignoreCase = true)
        }
    }
}
