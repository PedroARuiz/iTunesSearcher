package org.edrodev.itunessearcher.search.presentation

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.edrodev.itunessearcher.search.domain.usecase.SearchTracksUseCase
import org.edrodev.itunessearcher.track.domain.model.Track
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val searchTracks = mockk<SearchTracksUseCase>()

    private fun track(id: Long, name: String) = Track(
        id = id,
        name = name,
        artistName = "Artist",
        collectionName = null,
        artworkUrl = null,
        genre = null,
        releaseDate = null,
        durationMillis = null,
        previewUrl = null,
    )

    private fun viewModel() = SearchViewModel(searchTracks)

    @Test
    fun `stays Idle when the query is shorter than the minimum length`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = viewModel()

            viewModel.uiState.test {
                assertThat(awaitItem()).isEqualTo(SearchUiState.Idle)
                viewModel.onQueryChange("a")
                advanceTimeBy(400)
                expectNoEvents()
            }
            coVerify(exactly = 0) { searchTracks(any()) }
        }

    @Test
    fun `emits Success when the query returns results`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val results = listOf(track(1L, "Song"))
            coEvery { searchTracks("beatles") } returns results
            val viewModel = viewModel()

            viewModel.uiState.test {
                assertThat(awaitItem()).isEqualTo(SearchUiState.Idle)
                viewModel.onQueryChange("beatles")
                advanceTimeBy(400)
                assertThat(awaitItem()).isEqualTo(SearchUiState.Loading)
                assertThat(awaitItem()).isEqualTo(SearchUiState.Success(results))
                cancelAndConsumeRemainingEvents()
            }
        }

    @Test
    fun `emits Empty when the query returns no results`() =
        runTest(mainDispatcherRule.testDispatcher) {
            coEvery { searchTracks("beatles") } returns emptyList()
            val viewModel = viewModel()

            viewModel.uiState.test {
                assertThat(awaitItem()).isEqualTo(SearchUiState.Idle)
                viewModel.onQueryChange("beatles")
                advanceTimeBy(400)
                assertThat(awaitItem()).isEqualTo(SearchUiState.Loading)
                assertThat(awaitItem()).isEqualTo(SearchUiState.Empty)
                cancelAndConsumeRemainingEvents()
            }
        }

    @Test
    fun `emits Error when the use case throws`() =
        runTest(mainDispatcherRule.testDispatcher) {
            coEvery { searchTracks("beatles") } throws RuntimeException("boom")
            val viewModel = viewModel()

            viewModel.uiState.test {
                assertThat(awaitItem()).isEqualTo(SearchUiState.Idle)
                viewModel.onQueryChange("beatles")
                advanceTimeBy(400)
                assertThat(awaitItem()).isEqualTo(SearchUiState.Loading)
                assertThat(awaitItem()).isEqualTo(SearchUiState.Error)
                cancelAndConsumeRemainingEvents()
            }
        }

    @Test
    fun `debounces rapid query changes into a single search`() =
        runTest(mainDispatcherRule.testDispatcher) {
            coEvery { searchTracks("beat") } returns listOf(track(1L, "Song"))
            val viewModel = viewModel()

            viewModel.uiState.test {
                assertThat(awaitItem()).isEqualTo(SearchUiState.Idle)
                viewModel.onQueryChange("be")
                advanceTimeBy(100)
                viewModel.onQueryChange("bea")
                advanceTimeBy(100)
                viewModel.onQueryChange("beat")
                advanceTimeBy(400)
                assertThat(awaitItem()).isEqualTo(SearchUiState.Loading)
                assertThat(awaitItem()).isEqualTo(SearchUiState.Success(listOf(track(1L, "Song"))))
                cancelAndConsumeRemainingEvents()
            }
            coVerify(exactly = 1) { searchTracks(any()) }
            coVerify(exactly = 1) { searchTracks("beat") }
        }

    @Test
    fun `cancels the in-flight search when the query changes`() =
        runTest(mainDispatcherRule.testDispatcher) {
            coEvery { searchTracks("aa") } coAnswers {
                delay(1_000)
                listOf(track(1L, "Old"))
            }
            coEvery { searchTracks("bb") } coAnswers {
                delay(1_000)
                listOf(track(2L, "New"))
            }
            val viewModel = viewModel()

            viewModel.uiState.test {
                assertThat(awaitItem()).isEqualTo(SearchUiState.Idle)

                viewModel.onQueryChange("aa")
                advanceTimeBy(400)
                assertThat(awaitItem()).isEqualTo(SearchUiState.Loading)

                viewModel.onQueryChange("bb")
                advanceTimeBy(400)
                advanceTimeBy(1_000)

                assertThat(awaitItem()).isEqualTo(SearchUiState.Success(listOf(track(2L, "New"))))
                cancelAndConsumeRemainingEvents()
            }
            coVerify(exactly = 1) { searchTracks("aa") }
            coVerify(exactly = 1) { searchTracks("bb") }
        }

    @Test
    fun `retry runs the search again after an error`() =
        runTest(mainDispatcherRule.testDispatcher) {
            coEvery { searchTracks("beatles") } throws RuntimeException("boom")
            val viewModel = viewModel()

            viewModel.uiState.test {
                assertThat(awaitItem()).isEqualTo(SearchUiState.Idle)
                viewModel.onQueryChange("beatles")
                advanceTimeBy(400)
                assertThat(awaitItem()).isEqualTo(SearchUiState.Loading)
                assertThat(awaitItem()).isEqualTo(SearchUiState.Error)

                val results = listOf(track(1L, "Song"))
                coEvery { searchTracks("beatles") } returns results
                viewModel.retry()
                advanceTimeBy(400)
                assertThat(awaitItem()).isEqualTo(SearchUiState.Loading)
                assertThat(awaitItem()).isEqualTo(SearchUiState.Success(results))
                cancelAndConsumeRemainingEvents()
            }
            coVerify(exactly = 2) { searchTracks("beatles") }
        }
}
