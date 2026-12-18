package com.example.naturenearby.ui.navigation

import kotlinx.serialization.Serializable

/** Типизированные маршруты (Navigation Compose 2.8+). Аргументы передаются как поля класса. */
@Serializable data object FeedRoute
@Serializable data object SearchRoute
@Serializable data object FavoritesRoute
@Serializable data class ObservationRoute(val id: Long)
@Serializable data class SpeciesRoute(val id: Long)
