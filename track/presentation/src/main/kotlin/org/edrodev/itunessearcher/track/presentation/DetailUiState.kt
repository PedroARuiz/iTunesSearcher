package org.edrodev.itunessearcher.track.presentation

import org.edrodev.itunessearcher.track.domain.model.Track

sealed interface DetailUiState {
    data object Loading : DetailUiState
    data class Success(val track: Track) : DetailUiState
    data object Empty : DetailUiState
    data object Error : DetailUiState
}
