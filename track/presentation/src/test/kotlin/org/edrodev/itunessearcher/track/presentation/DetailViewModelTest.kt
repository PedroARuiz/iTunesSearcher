package org.edrodev.itunessearcher.track.presentation

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.edrodev.itunessearcher.track.domain.model.Track
import org.edrodev.itunessearcher.track.domain.usecase.GetTrackUseCase
import org.junit.Rule
import org.junit.Test

class DetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val getTrack = mockk<GetTrackUseCase>()

    private val track = Track(
        id = 1L,
        name = "Song",
        artistName = "Artist",
        collectionName = null,
        artworkUrl = null,
        genre = null,
        releaseDate = null,
        durationMillis = null,
        previewUrl = null,
    )

    private fun viewModel() = DetailViewModel(
        savedStateHandle = SavedStateHandle(mapOf(DETAIL_TRACK_ID_ARG to track.id)),
        getTrack = getTrack,
    )

    @Test
    fun `emits Success when the track is found`() = runTest(mainDispatcherRule.testDispatcher) {
        coEvery { getTrack(track.id) } returns track

        viewModel().state.test {
            assertThat(awaitItem()).isEqualTo(DetailUiState.Loading)
            assertThat(awaitItem()).isEqualTo(DetailUiState.Success(track))
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `emits Empty when the track is not found`() = runTest(mainDispatcherRule.testDispatcher) {
        coEvery { getTrack(track.id) } returns null

        viewModel().state.test {
            assertThat(awaitItem()).isEqualTo(DetailUiState.Loading)
            assertThat(awaitItem()).isEqualTo(DetailUiState.Empty)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `emits Error when the use case throws`() = runTest(mainDispatcherRule.testDispatcher) {
        coEvery { getTrack(track.id) } throws RuntimeException("boom")

        viewModel().state.test {
            assertThat(awaitItem()).isEqualTo(DetailUiState.Loading)
            assertThat(awaitItem()).isEqualTo(DetailUiState.Error)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `retry runs the use case again`() = runTest(mainDispatcherRule.testDispatcher) {
        coEvery { getTrack(track.id) } returns track
        val viewModel = viewModel()

        viewModel.state.test {
            assertThat(awaitItem()).isEqualTo(DetailUiState.Loading)
            assertThat(awaitItem()).isEqualTo(DetailUiState.Success(track))

            viewModel.retry()
            assertThat(awaitItem()).isEqualTo(DetailUiState.Loading)
            assertThat(awaitItem()).isEqualTo(DetailUiState.Success(track))
            cancelAndIgnoreRemainingEvents()
        }

        coVerify(exactly = 2) { getTrack(track.id) }
    }
}
