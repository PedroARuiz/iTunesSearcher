package org.edrodev.itunessearcher.search.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.edrodev.itunessearcher.core.ui.component.EmptyContent
import org.edrodev.itunessearcher.core.ui.component.ErrorContent
import org.edrodev.itunessearcher.core.ui.component.LoadingContent
import org.edrodev.itunessearcher.search.presentation.component.TrackRow
import org.koin.androidx.compose.koinViewModel

@Composable
fun SearchScreen(
    onTrackClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = koinViewModel(),
) {
    val query by viewModel.query.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SearchScreen(
        query = query,
        uiState = uiState,
        onQueryChange = viewModel::onQueryChange,
        onTrackClick = onTrackClick,
        onRetry = viewModel::retry,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SearchScreen(
    query: String,
    uiState: SearchUiState,
    onQueryChange: (String) -> Unit,
    onTrackClick: (Long) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Box(modifier = modifier.fillMaxSize()) {
        SearchBar(
            modifier = Modifier.align(Alignment.TopCenter),
            expanded = expanded,
            onExpandedChange = { expanded = it },
            inputField = {
                SearchBarDefaults.InputField(
                    query = query,
                    onQueryChange = onQueryChange,
                    onSearch = { expanded = false },
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                    placeholder = { Text(stringResource(R.string.search_hint)) },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_search),
                            contentDescription = null,
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_clear),
                                    contentDescription = stringResource(R.string.search_clear),
                                )
                            }
                        }
                    },
                )
            },
        ) {
            SearchResults(
                uiState = uiState,
                onTrackClick = onTrackClick,
                onRetry = onRetry,
            )
        }
    }
}

@Composable
private fun SearchResults(
    uiState: SearchUiState,
    onTrackClick: (Long) -> Unit,
    onRetry: () -> Unit,
) {
    when (uiState) {
        SearchUiState.Idle -> EmptyContent(message = stringResource(R.string.search_idle))
        SearchUiState.Loading -> LoadingContent()
        SearchUiState.Empty -> EmptyContent(message = stringResource(R.string.search_empty))
        SearchUiState.Error -> ErrorContent(
            message = stringResource(R.string.search_error),
            onRetry = onRetry,
        )

        is SearchUiState.Success -> LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(items = uiState.tracks, key = { it.id }) { track ->
                TrackRow(track = track, onClick = { onTrackClick(track.id) })
            }
        }
    }
}
