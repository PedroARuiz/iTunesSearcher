package org.edrodev.itunessearcher.search.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import org.edrodev.itunessearcher.search.domain.usecase.SearchTracksUseCase
import kotlin.coroutines.cancellation.CancellationException

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class SearchViewModel(
    private val searchTracks: SearchTracksUseCase,
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val retryTrigger = MutableStateFlow(0)

    val uiState: StateFlow<SearchUiState> = combine(
        _query.debounce(DEBOUNCE_MILLIS).map(String::trim).distinctUntilChanged(),
        retryTrigger,
    ) { term, _ -> term }
        .flatMapLatest(::searchFlow)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(SUBSCRIPTION_TIMEOUT_MILLIS),
            initialValue = SearchUiState.Idle,
        )

    fun onQueryChange(value: String) {
        _query.value = value
    }

    fun retry() {
        retryTrigger.update { it + 1 }
    }

    private fun searchFlow(term: String): Flow<SearchUiState> = flow {
        if (term.length < MIN_QUERY_LENGTH) {
            emit(SearchUiState.Idle)
            return@flow
        }
        emit(SearchUiState.Loading)
        val tracks = searchTracks(term)
        emit(if (tracks.isEmpty()) SearchUiState.Empty else SearchUiState.Success(tracks))
    }.catch { throwable ->
        if (throwable is CancellationException) throw throwable
        emit(SearchUiState.Error)
    }

    private companion object {
        const val DEBOUNCE_MILLIS = 300L
        const val MIN_QUERY_LENGTH = 2
        const val SUBSCRIPTION_TIMEOUT_MILLIS = 5_000L
    }
}
