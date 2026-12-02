package org.edrodev.itunessearcher.track.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.edrodev.itunessearcher.track.domain.usecase.GetTrackUseCase
import kotlin.coroutines.cancellation.CancellationException

const val DETAIL_TRACK_ID_ARG = "trackId"

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val getTrack: GetTrackUseCase,
) : ViewModel() {

    private val trackId: Long = checkNotNull(savedStateHandle[DETAIL_TRACK_ID_ARG])

    private val _state = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
    val state: StateFlow<DetailUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun retry() = load()

    private fun load() {
        _state.value = DetailUiState.Loading
        viewModelScope.launch {
            _state.value = try {
                getTrack(trackId)?.let(DetailUiState::Success) ?: DetailUiState.Empty
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                DetailUiState.Error
            }
        }
    }
}
