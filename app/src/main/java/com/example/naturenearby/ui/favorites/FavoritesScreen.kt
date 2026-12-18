package com.example.naturenearby.ui.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.naturenearby.R
import com.example.naturenearby.ui.AppViewModelProvider
import com.example.naturenearby.ui.components.FavoriteButton
import com.example.naturenearby.ui.components.LoadingState
import com.example.naturenearby.ui.components.MessageState
import com.example.naturenearby.ui.components.ObservationCard

@Composable
fun FavoritesScreen(
    onObservationClick: (Long) -> Unit,
    viewModel: FavoritesViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    FavoritesContent(state = state, onEvent = viewModel::onEvent, onObservationClick = onObservationClick)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesContent(
    state: FavoritesUiState,
    onEvent: (FavoritesEvent) -> Unit,
    onObservationClick: (Long) -> Unit
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.nav_favorites)) }) }
    ) { padding ->
        when {
            state.isLoading -> LoadingState(Modifier.padding(padding))
            state.items.isEmpty() -> MessageState(
                icon = Icons.Filled.FavoriteBorder,
                title = stringResource(R.string.favorites_empty),
                subtitle = stringResource(R.string.favorites_empty_hint),
                modifier = Modifier.padding(padding)
            )
            else -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
            ) {
                items(state.items, key = { it.id }) { observation ->
                    ObservationCard(
                        observation = observation,
                        onClick = { onObservationClick(observation.id) },
                        overlay = {
                            FavoriteButton(
                                isFavorite = observation.isFavorite,
                                onClick = { onEvent(FavoritesEvent.FavoriteToggled(observation)) },
                                modifier = Modifier.align(Alignment.TopEnd)
                            )
                        }
                    )
                }
            }
        }
    }
}
