package org.edrodev.itunessearcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import org.edrodev.itunessearcher.core.ui.theme.ITunesSearcherTheme
import org.edrodev.itunessearcher.search.presentation.SearchScreen
import org.edrodev.itunessearcher.track.presentation.DETAIL_TRACK_ID_ARG
import org.edrodev.itunessearcher.track.presentation.DetailScreen

private const val SEARCH_ROUTE = "search"
private const val DETAIL_ROUTE = "track"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ITunesSearcherTheme {
                ITunesSearcherApp()
            }
        }
    }
}

@Composable
fun ITunesSearcherApp() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = SEARCH_ROUTE) {
        composable(route = SEARCH_ROUTE) {
            SearchScreen(
                onTrackClick = { trackId -> navController.navigate("$DETAIL_ROUTE/$trackId") },
            )
        }
        composable(
            route = "$DETAIL_ROUTE/{$DETAIL_TRACK_ID_ARG}",
            arguments = listOf(navArgument(DETAIL_TRACK_ID_ARG) { type = NavType.LongType }),
        ) {
            DetailScreen(onNavigateBack = { navController.popBackStack() })
        }
    }
}
