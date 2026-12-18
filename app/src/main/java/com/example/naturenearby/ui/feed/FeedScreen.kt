package com.example.naturenearby.ui.feed

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.naturenearby.R
import com.example.naturenearby.domain.model.IconicTaxon
import com.example.naturenearby.domain.model.Region
import com.example.naturenearby.ui.AppViewModelProvider
import com.example.naturenearby.ui.components.ErrorState
import com.example.naturenearby.ui.components.FavoriteButton
import com.example.naturenearby.ui.components.LoadingState
import com.example.naturenearby.ui.components.MessageState
import com.example.naturenearby.ui.components.ObservationCard
import com.example.naturenearby.ui.util.message

/** «Умная» обёртка: достаёт ViewModel и состояние. Сам UI живёт в [FeedContent]. */
@Composable
fun FeedScreen(
    onObservationClick: (Long) -> Unit,
    viewModel: FeedViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    FeedContent(state = state, onEvent = viewModel::onEvent, onObservationClick = onObservationClick)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedContent(
    state: FeedUiState,
    onEvent: (FeedEvent) -> Unit,
    onObservationClick: (Long) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState()

    // Если данные уже есть, ошибку сети показываем снэкбаром (старые данные остаются на экране)
    val errorText = state.error?.message()
    val retryLabel = stringResource(R.string.retry)
    LaunchedEffect(state.error) {
        if (state.error != null && state.observations.isNotEmpty() && errorText != null) {
            val result = snackbarHostState.showSnackbar(errorText, actionLabel = retryLabel)
            onEvent(FeedEvent.ErrorShown)
            if (result == SnackbarResult.ActionPerformed) onEvent(FeedEvent.Refresh)
        }
    }

    // Новый фильтр: прокручиваем список к началу
    LaunchedEffect(state.filter) { listState.scrollToItem(0) }

    // Подгрузка следующей страницы при приближении к концу списка
    val shouldLoadMore by remember {
        derivedStateOf {
            val info = listState.layoutInfo
            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: 0
            info.totalItemsCount > 0 && lastVisible >= info.totalItemsCount - 3
        }
    }
    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore) onEvent(FeedEvent.LoadMore)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    RegionSelector(
                        selected = state.filter.region,
                        onSelected = { onEvent(FeedEvent.RegionSelected(it)) }
                    )
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            TaxonFilterRow(
                selected = state.filter.taxon,
                onSelected = { onEvent(FeedEvent.TaxonSelected(it)) }
            )
            PullToRefreshBox(
                isRefreshing = state.isRefreshing && state.observations.isNotEmpty(),
                onRefresh = { onEvent(FeedEvent.Refresh) },
                modifier = Modifier.fillMaxSize()
            ) {
                when {
                    state.observations.isEmpty() && state.isRefreshing -> LoadingState()
                    state.observations.isEmpty() && state.error != null ->
                        ErrorState(error = state.error, onRetry = { onEvent(FeedEvent.Refresh) })
                    state.observations.isEmpty() -> MessageState(
                        icon = Icons.Filled.Explore,
                        title = stringResource(R.string.feed_empty),
                        subtitle = stringResource(R.string.feed_empty_hint)
                    )
                    else -> LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(state.observations, key = { it.id }) { observation ->
                            ObservationCard(
                                observation = observation,
                                onClick = { onObservationClick(observation.id) },
                                overlay = {
                                    FavoriteButton(
                                        isFavorite = observation.isFavorite,
                                        onClick = { onEvent(FeedEvent.FavoriteToggled(observation)) },
                                        modifier = Modifier.align(Alignment.TopEnd)
                                    )
                                }
                            )
                        }
                        if (state.isLoadingMore) {
                            item {
                                Box(Modifier.fillMaxWidth().padding(8.dp), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RegionSelector(selected: Region, onSelected: (Region) -> Unit) {
    // Простое UI-состояние: переживает поворот экрана благодаря rememberSaveable
    var expanded by rememberSaveable { mutableStateOf(false) }
    Box {
        TextButton(onClick = { expanded = true }) {
            Icon(Icons.Filled.LocationOn, contentDescription = stringResource(R.string.choose_region))
            Spacer(Modifier.width(4.dp))
            Text(selected.title)
            Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            Region.entries.forEach { region ->
                DropdownMenuItem(
                    text = { Text(region.title) },
                    onClick = {
                        expanded = false
                        onSelected(region)
                    }
                )
            }
        }
    }
}

@Composable
private fun TaxonFilterRow(selected: IconicTaxon?, onSelected: (IconicTaxon?) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            FilterChip(
                selected = selected == null,
                onClick = { onSelected(null) },
                label = { Text(stringResource(R.string.all_taxa)) }
            )
        }
        items(IconicTaxon.entries) { taxon ->
            FilterChip(
                selected = selected == taxon,
                onClick = { onSelected(taxon) },
                label = { Text(taxon.title) }
            )
        }
    }
}
