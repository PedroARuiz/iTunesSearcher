package org.edrodev.itunessearcher.search.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.edrodev.itunessearcher.track.domain.model.Track
import org.junit.Rule
import org.junit.Test

class SearchScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val track = Track(
        id = 1L,
        name = "Bohemian Rhapsody",
        artistName = "Queen",
        collectionName = null,
        artworkUrl = null,
        genre = null,
        releaseDate = null,
        durationMillis = null,
        previewUrl = null,
    )

    @Test
    fun showsQueryAndClearInvokesCallback() {
        var cleared = false
        composeRule.setContent {
            SearchScreen(
                query = "beatles",
                uiState = SearchUiState.Idle,
                onQueryChange = { if (it.isEmpty()) cleared = true },
                onTrackClick = {},
                onRetry = {},
            )
        }

        composeRule.onNodeWithText("beatles").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Clear").performClick()

        assert(cleared)
    }

    @Test
    fun showsResultsAndClickInvokesCallback() {
        var clickedId: Long? = null
        composeRule.setContent {
            SearchScreen(
                query = "queen",
                uiState = SearchUiState.Success(listOf(track)),
                onQueryChange = {},
                onTrackClick = { clickedId = it },
                onRetry = {},
            )
        }

        composeRule.onNode(hasSetTextAction()).performClick()
        composeRule.onNodeWithText("Bohemian Rhapsody").assertIsDisplayed()
        composeRule.onNodeWithText("Bohemian Rhapsody").performClick()

        assert(clickedId == track.id)
    }
}
