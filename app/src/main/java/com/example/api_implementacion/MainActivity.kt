package com.example.api_implementacion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.api_implementacion.ui.screens.FavoritesScreen
import com.example.api_implementacion.ui.screens.HomeScreen
import com.example.api_implementacion.ui.screens.MarginsScreen
import com.example.api_implementacion.ui.screens.MatchDetailScreen
import com.example.api_implementacion.ui.theme.APIImplementacionTheme
import com.example.api_implementacion.viewmodel.BettingViewModel
import com.example.api_implementacion.viewmodel.FavoritesViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            APIImplementacionTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val viewModel: BettingViewModel = hiltViewModel()
                    val uiState by viewModel.uiState.collectAsState()
                    val navController = rememberNavController()

                    NavHost(navController = navController, startDestination = "home") {
                        composable("home") {
                            HomeScreen(
                                uiState = uiState,
                                onRefresh = { viewModel.refreshMatches(force = true) },
                                onSelectLeague = { league -> viewModel.selectLeague(league) },
                                onMatchClick = { match ->
                                    viewModel.selectMatch(match)
                                    navController.navigate("detail")
                                },
                                onNavigateMargins = {
                                    navController.navigate("margins")
                                },
                                onNavigateFavorites = {
                                    navController.navigate("favorites")
                                },
                                onFavoriteClick = { match ->
                                    viewModel.toggleFavorite(match)
                                }
                            )
                        }
                        composable("detail") {
                            val isFav = uiState.selectedMatch?.let { m ->
                                m.id.toIntOrNull() in uiState.favoriteIds
                            } ?: false
                            val currentMatch = uiState.matches.find { it.id == uiState.selectedMatch?.id } ?: uiState.selectedMatch
                            MatchDetailScreen(
                                match = currentMatch,
                                isFavorite = isFav,
                                onFavoriteClick = {
                                    currentMatch?.let { m -> viewModel.toggleFavorite(m) }
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("margins") {
                            MarginsScreen(
                                margins = uiState.margins,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("favorites") {
                            val favViewModel: FavoritesViewModel = hiltViewModel()
                            val favState by favViewModel.uiState.collectAsState()
                            FavoritesScreen(
                                favorites = favState.favorites,
                                isLoading = favState.loading,
                                onBack = { navController.popBackStack() },
                                onRemoveFavorite = { fav -> favViewModel.remove(fav) },
                                onMatchClick = { match ->
                                    viewModel.selectMatch(match)
                                    navController.navigate("detail")
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
