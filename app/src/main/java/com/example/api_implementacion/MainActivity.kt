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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.api_implementacion.ui.screens.HomeScreen
import com.example.api_implementacion.ui.screens.MarginsScreen
import com.example.api_implementacion.ui.screens.MatchDetailScreen
import com.example.api_implementacion.ui.theme.APIImplementacionTheme
import com.example.api_implementacion.viewmodel.BettingViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = (application as BettingApplication).container

        setContent {
            APIImplementacionTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val viewModel: BettingViewModel = viewModel(
                        factory = BettingViewModel.provideFactory(appContainer.bettingRepository)
                    )
                    val uiState by viewModel.uiState.collectAsState()
                    val navController = rememberNavController()

                    NavHost(navController = navController, startDestination = "home") {
                        composable("home") {
                            HomeScreen(
                                uiState = uiState,
                                onRefresh = { viewModel.loadPredictions() },
                                onSelectLeague = { league -> viewModel.selectLeague(league) },
                                onMatchClick = { match ->
                                    viewModel.selectMatch(match)
                                    navController.navigate("detail")
                                },
                                onNavigateMargins = {
                                    navController.navigate("margins")
                                }
                            )
                        }
                        composable("detail") {
                            MatchDetailScreen(
                                match = uiState.selectedMatch,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("margins") {
                            MarginsScreen(
                                margins = uiState.margins,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
