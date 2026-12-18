package com.example.naturenearby.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.naturenearby.R
import com.example.naturenearby.domain.model.Observation
import com.example.naturenearby.ui.AppViewModelProvider
import com.example.naturenearby.ui.components.LoadingState
import com.example.naturenearby.ui.components.MessageState
import com.example.naturenearby.ui.util.formatDate

@Composable
fun ObservationDetailScreen(
    onBack: () -> Unit,
    onOpenSpecies: (Long) -> Unit,
    viewModel: ObservationDetailViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ObservationDetailContent(
        state = state,
        onEvent = viewModel::onEvent,
        onBack = onBack,
        onOpenSpecies = onOpenSpecies
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ObservationDetailContent(
    state: ObservationDetailUiState,
    onEvent: (ObservationDetailEvent) -> Unit,
    onBack: () -> Unit,
    onOpenSpecies: (Long) -> Unit
) {
    val observation = state.observation
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(observation?.title ?: stringResource(R.string.unknown_species), maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                actions = {
                    if (observation != null) {
                        IconButton(onClick = { onEvent(ObservationDetailEvent.FavoriteToggled) }) {
                            Icon(
                                imageVector = if (observation.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = stringResource(
                                    if (observation.isFavorite) R.string.remove_favorite else R.string.add_favorite
                                )
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        when {
            state.isLoading -> LoadingState(Modifier.padding(padding))
            observation == null -> MessageState(
                icon = Icons.Filled.Explore,
                title = stringResource(R.string.detail_not_found),
                modifier = Modifier.padding(padding)
            )
            else -> ObservationDetails(observation, onOpenSpecies, Modifier.padding(padding))
        }
    }
}

@Composable
private fun ObservationDetails(
    observation: Observation,
    onOpenSpecies: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current
    Column(modifier = modifier.verticalScroll(rememberScrollState())) {
        AsyncImage(
            model = observation.photoUrl,
            contentDescription = observation.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        )
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = observation.title ?: stringResource(R.string.unknown_species),
                style = MaterialTheme.typography.headlineSmall
            )
            if (observation.scientificName != null && observation.scientificName != observation.title) {
                Text(
                    text = observation.scientificName,
                    style = MaterialTheme.typography.titleMedium,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            InfoRow(stringResource(R.string.detail_observer), observation.observer)
            InfoRow(stringResource(R.string.detail_date), formatDate(observation.observedOn))
            InfoRow(stringResource(R.string.detail_place), observation.place)
            if (observation.latitude != null && observation.longitude != null) {
                InfoRow(
                    stringResource(R.string.detail_coordinates),
                    "%.4f, %.4f".format(observation.latitude, observation.longitude)
                )
            }
            InfoRow(stringResource(R.string.detail_quality), qualityText(observation.qualityGrade))

            if (observation.taxonId != null) {
                Button(
                    onClick = { onOpenSpecies(observation.taxonId) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text(stringResource(R.string.about_species)) }
            }
            OutlinedButton(
                onClick = { uriHandler.openUri(observation.uri) },
                modifier = Modifier.fillMaxWidth()
            ) { Text(stringResource(R.string.open_in_inaturalist)) }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String?) {
    if (value.isNullOrBlank()) return
    Row {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(120.dp)
        )
        Text(text = value, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun qualityText(grade: String?): String? = when (grade) {
    "research" -> stringResource(R.string.quality_research)
    "needs_id" -> stringResource(R.string.quality_needs_id)
    "casual" -> stringResource(R.string.quality_casual)
    else -> null
}
