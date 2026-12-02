package org.edrodev.itunessearcher.search.presentation

import org.edrodev.itunessearcher.track.domain.model.Track

sealed interface SearchUiState {
    data object Idle : SearchUiState
    data object Loading : SearchUiState
    data class Success(val tracks: List<Track>) : SearchUiState
    data object Empty : SearchUiState
    data object Error : SearchUiState
}
