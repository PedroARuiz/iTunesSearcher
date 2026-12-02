package org.edrodev.itunessearcher.search.presentation.component

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.edrodev.itunessearcher.track.domain.model.Track
import org.junit.Rule
import org.junit.Test

class TrackRowTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val track = Track(
        id = 42L,
        name = "Don't Stop Me Now",
        artistName = "Queen",
        collectionName = null,
        artworkUrl = null,
        genre = null,
        releaseDate = null,
        durationMillis = null,
        previewUrl = null,
    )

    @Test
    fun rendersTrackAndClickInvokesCallback() {
        var clicked = false
        composeRule.setContent {
            TrackRow(track = track, onClick = { clicked = true })
        }

        composeRule.onNodeWithText("Don't Stop Me Now").assertIsDisplayed()
        composeRule.onNodeWithText("Queen").assertIsDisplayed()
        composeRule.onNodeWithText("Don't Stop Me Now").performClick()

        assert(clicked)
    }
}
