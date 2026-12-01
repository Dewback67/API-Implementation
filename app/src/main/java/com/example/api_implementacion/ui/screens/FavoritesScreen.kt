package com.example.api_implementacion.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.api_implementacion.model.FavoriteMatch
import com.example.api_implementacion.model.MatchModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    favorites: List<FavoriteMatch>,
    isLoading: Boolean,
    onBack: () -> Unit,
    onRemoveFavorite: (FavoriteMatch) -> Unit,
    onMatchClick: (MatchModel) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Favorite Matches") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (favorites.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                Text(text = "Aún no tienes favoritos", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.outline)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(favorites) { favorite ->
                    FavoriteCard(
                        favorite = favorite,
                        onRemove = { onRemoveFavorite(favorite) },
                        onClick = {
                            val matchModel = MatchModel(
                                id = favorite.id.toString(),
                                league = favorite.league,
                                homeTeam = favorite.homeTeam,
                                awayTeam = favorite.awayTeam,
                                kickoffUtc = favorite.kickoffUtc,
                                fairOddsHome = favorite.oddsHomeAtSave,
                                fairOddsDraw = favorite.oddsDrawAtSave,
                                fairOddsAway = favorite.oddsAwayAtSave,
                                fairProbHome = favorite.probHomeAtSave,
                                fairProbDraw = favorite.probDrawAtSave,
                                fairProbAway = favorite.probAwayAtSave,
                                fairSource = "Favorites",
                                status = "saved",
                                valueEdge = null,
                                valueBookmaker = null
                            )
                            onMatchClick(matchModel)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun FavoriteCard(
    favorite: FavoriteMatch,
    onRemove: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = favorite.league,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onRemove) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Remove Favorite",
                        tint = Color(0xFFE53935)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "${favorite.homeTeam} vs ${favorite.awayTeam}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Kickoff: ${favorite.kickoffUtc}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OddsItem(label = "1", odds = favorite.oddsHomeAtSave, prob = favorite.probHomeAtSave)
                OddsItem(label = "X", odds = favorite.oddsDrawAtSave, prob = favorite.probDrawAtSave)
                OddsItem(label = "2", odds = favorite.oddsAwayAtSave, prob = favorite.probAwayAtSave)
            }
        }
    }
}
