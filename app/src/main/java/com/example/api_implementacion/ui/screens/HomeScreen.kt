package com.example.api_implementacion.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.api_implementacion.model.MatchModel
import com.example.api_implementacion.viewmodel.BettingUiState
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: BettingUiState,
    onRefresh: () -> Unit,
    onSelectLeague: (String?) -> Unit,
    onMatchClick: (MatchModel) -> Unit,
    onNavigateMargins: () -> Unit,
    onNavigateFavorites: () -> Unit,
    onFavoriteClick: (MatchModel) -> Unit
) {
    val leagues = remember(uiState.matches) {
        uiState.matches.map { it.league }.distinct()
    }

    val filteredMatches = remember(uiState.matches, uiState.selectedLeague) {
        if (uiState.selectedLeague == null) {
            uiState.matches
        } else {
            uiState.matches.filter { it.league == uiState.selectedLeague }
        }
    }

    val lastUpdateText = remember(uiState.lastUpdate) {
        if (uiState.lastUpdate == null) {
            "Nunca actualizado"
        } else {
            val diffMins = (System.currentTimeMillis() - uiState.lastUpdate) / (1000 * 60)
            when {
                diffMins < 1 -> "Actualizado hace un momento"
                diffMins < 60 -> "Actualizado hace $diffMins min"
                else -> "Actualizado hace ${diffMins / 60} h"
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("TipsAudit Betting Info", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onNavigateFavorites) {
                        Icon(Icons.Default.Favorite, contentDescription = "Favorites", tint = Color(0xFFE53935))
                    }
                    IconButton(onClick = onNavigateMargins) {
                        Icon(Icons.Default.Info, contentDescription = "Margins")
                    }
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            if (uiState.softError != null) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Text(
                        text = uiState.softError,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Text(
                text = lastUpdateText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(vertical = 2.dp)
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Data: TipsAudit (Fair Odds & Probabilities)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            if (leagues.isNotEmpty()) {
                Text(
                    text = "Leagues",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    item {
                        FilterChip(
                            selected = uiState.selectedLeague == null,
                            onClick = { onSelectLeague(null) },
                            label = { Text("All") }
                        )
                    }
                    items(leagues) { league ->
                        FilterChip(
                            selected = uiState.selectedLeague == league,
                            onClick = { onSelectLeague(league) },
                            label = { Text(league) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (uiState.errorMessage != null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "Error: ${uiState.errorMessage}", color = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = onRefresh) {
                            Text("Retry")
                        }
                    }
                }
            } else if (filteredMatches.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "No upcoming matches available", style = MaterialTheme.typography.bodyLarge)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredMatches) { match ->
                        val isFav = match.id.toIntOrNull() in uiState.favoriteIds
                        MatchCard(
                            match = match,
                            isFavorite = isFav,
                            onClick = { onMatchClick(match) },
                            onFavoriteClick = { onFavoriteClick(match) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MatchCard(
    match: MatchModel,
    isFavorite: Boolean = false,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit = {}
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = match.league,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = match.kickoffUtc,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.outline
                    )
                    IconButton(onClick = onFavoriteClick) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Toggle Favorite",
                            tint = if (isFavorite) Color(0xFFE53935) else MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = match.homeTeam, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(text = match.awayTeam, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
                if (match.homeScore != null && match.awayScore != null) {
                    Text(
                        text = "${match.homeScore} - ${match.awayScore}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OddsItem(label = "1 (Home)", odds = match.fairOddsHome, prob = match.fairProbHome)
                OddsItem(label = "X (Draw)", odds = match.fairOddsDraw, prob = match.fairProbDraw)
                OddsItem(label = "2 (Away)", odds = match.fairOddsAway, prob = match.fairProbAway)
            }

            if (match.valueEdge != null && match.valueEdge > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = " Value Bet (${match.valueBookmaker ?: "Best"}): Edge ${String.format(Locale.US, "%.1f", match.valueEdge * 100)}% ",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun OddsItem(label: String, odds: Double, prob: Double) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
        Text(text = String.format(Locale.US, "%.2f", odds), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
        Text(text = "${String.format(Locale.US, "%.1f", prob * 100)}%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
    }
}
