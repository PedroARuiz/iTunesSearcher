package org.edrodev.itunessearcher

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.edrodev.itunessearcher.core.ui.theme.ITunesSearcherTheme
import org.edrodev.itunessearcher.search.domain.repository.SearchRepository
import org.edrodev.itunessearcher.track.domain.model.Track
import org.edrodev.itunessearcher.track.domain.repository.TrackRepository
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.loadKoinModules
import org.koin.core.context.unloadKoinModules
import org.koin.dsl.module

@RunWith(AndroidJUnit4::class)
class NavigationTest {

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

    private val testModule = module {
        single<SearchRepository> {
            object : SearchRepository {
                override suspend fun search(term: String): List<Track> =
                    if (term.length >= 2) listOf(track) else emptyList()
            }
        }
        single<TrackRepository> {
            object : TrackRepository {
                override suspend fun getTrack(id: Long): Track? = track.takeIf { it.id == id }
            }
        }
    }

    @Before
    fun overrideRepositories() {
        loadKoinModules(testModule)
    }

    @After
    fun restoreRepositories() {
        unloadKoinModules(testModule)
    }

    @Test
    fun searchResultNavigatesToDetail() {
        composeRule.setContent {
            ITunesSearcherTheme {
                ITunesSearcherApp()
            }
        }

        composeRule.onNode(hasSetTextAction()).performClick()
        composeRule.onNode(hasSetTextAction()).performTextInput("queen")

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Bohemian Rhapsody").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Bohemian Rhapsody").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("A Night at the Opera").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("A Night at the Opera").assertIsDisplayed()
    }
}
