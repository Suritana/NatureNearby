package com.example.naturenearby.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.naturenearby.R
import com.example.naturenearby.ui.detail.ObservationDetailScreen
import com.example.naturenearby.ui.favorites.FavoritesScreen
import com.example.naturenearby.ui.feed.FeedScreen
import com.example.naturenearby.ui.navigation.FavoritesRoute
import com.example.naturenearby.ui.navigation.FeedRoute
import com.example.naturenearby.ui.navigation.ObservationRoute
import com.example.naturenearby.ui.navigation.SearchRoute
import com.example.naturenearby.ui.navigation.SpeciesRoute
import com.example.naturenearby.ui.search.SearchScreen
import com.example.naturenearby.ui.species.SpeciesScreen

private data class TopLevelRoute<T : Any>(
    val route: T,
    @StringRes val label: Int,
    val icon: ImageVector
)

private val topLevelRoutes = listOf(
    TopLevelRoute(FeedRoute, R.string.nav_feed, Icons.Filled.Explore),
    TopLevelRoute(SearchRoute, R.string.nav_search, Icons.Filled.Search),
    TopLevelRoute(FavoritesRoute, R.string.nav_favorites, Icons.Filled.Favorite)
)

@Composable
fun NatureApp(navController: NavHostController = rememberNavController()) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    // Нижняя панель видна только на «верхнеуровневых» экранах
    val showBottomBar = topLevelRoutes.any { item ->
        currentDestination?.hierarchy?.any { it.hasRoute(item.route::class) } == true
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    topLevelRoutes.forEach { item ->
                        val selected = currentDestination?.hierarchy
                            ?.any { it.hasRoute(item.route::class) } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = null) },
                            label = { Text(stringResource(item.label)) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = FeedRoute,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            composable<FeedRoute> {
                FeedScreen(onObservationClick = { navController.navigate(ObservationRoute(it)) })
            }
            composable<SearchRoute> {
                SearchScreen(onSpeciesClick = { navController.navigate(SpeciesRoute(it)) })
            }
            composable<FavoritesRoute> {
                FavoritesScreen(onObservationClick = { navController.navigate(ObservationRoute(it)) })
            }
            composable<ObservationRoute> {
                ObservationDetailScreen(
                    onBack = { navController.navigateUp() },
                    onOpenSpecies = { navController.navigate(SpeciesRoute(it)) }
                )
            }
            composable<SpeciesRoute> {
                SpeciesScreen(onBack = { navController.navigateUp() })
            }
        }
    }
}
