package org.edrodev.itunessearcher.track.presentation

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.edrodev.itunessearcher.track.domain.model.Track
import org.junit.Rule
import org.junit.Test

class DetailScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val track = Track(
        id = 1L,
        name = "Bohemian Rhapsody",
        artistName = "Queen",
        collectionName = "A Night at the Opera",
        artworkUrl = null,
        genre = "Rock",
        releaseDate = "1975-10-31T12:00:00Z",
        durationMillis = 354_000L,
        previewUrl = null,
    )

    @Test
    fun showsProgressIndicatorWhenLoading() {
        composeRule.setContent {
            DetailScreen(state = DetailUiState.Loading, onNavigateBack = {}, onRetry = {})
        }

        composeRule
            .onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo))
            .assertIsDisplayed()
    }

    @Test
    fun showsNotFoundMessageWhenEmpty() {
        composeRule.setContent {
            DetailScreen(state = DetailUiState.Empty, onNavigateBack = {}, onRetry = {})
        }

        composeRule.onNodeWithText("Track not found").assertIsDisplayed()
    }

    @Test
    fun showsErrorAndRetryInvokesCallback() {
        var retried = false
        composeRule.setContent {
            DetailScreen(state = DetailUiState.Error, onNavigateBack = {}, onRetry = { retried = true })
        }

        composeRule.onNodeWithText("Something went wrong").assertIsDisplayed()
        composeRule.onNodeWithText("Retry").performClick()

        assert(retried)
    }

    @Test
    fun showsTrackDetailsWhenSuccess() {
        composeRule.setContent {
            DetailScreen(state = DetailUiState.Success(track), onNavigateBack = {}, onRetry = {})
        }

        composeRule.onAllNodesWithText("Bohemian Rhapsody").onFirst().assertIsDisplayed()
        composeRule.onNodeWithText("Queen").assertIsDisplayed()
        composeRule.onNodeWithText("A Night at the Opera").assertIsDisplayed()
        composeRule.onNodeWithText("Rock").assertIsDisplayed()
    }

    @Test
    fun backButtonInvokesNavigateBack() {
        var navigatedBack = false
        composeRule.setContent {
            DetailScreen(
                state = DetailUiState.Success(track),
                onNavigateBack = { navigatedBack = true },
                onRetry = {},
            )
        }

        composeRule.onNodeWithContentDescription("Back").performClick()

        assert(navigatedBack)
    }
}
