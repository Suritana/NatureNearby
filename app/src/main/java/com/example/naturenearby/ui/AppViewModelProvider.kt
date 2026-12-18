package com.example.naturenearby.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.naturenearby.NatureApplication
import com.example.naturenearby.ui.detail.ObservationDetailViewModel
import com.example.naturenearby.ui.favorites.FavoritesViewModel
import com.example.naturenearby.ui.feed.FeedViewModel
import com.example.naturenearby.ui.search.SearchViewModel
import com.example.naturenearby.ui.species.SpeciesViewModel

/** Фабрика ViewModel: достаёт репозиторий из контейнера приложения. */
object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer { FeedViewModel(natureApplication().container.repository, createSavedStateHandle()) }
        initializer { ObservationDetailViewModel(natureApplication().container.repository, createSavedStateHandle()) }
        initializer { SearchViewModel(natureApplication().container.repository) }
        initializer { SpeciesViewModel(natureApplication().container.repository, createSavedStateHandle()) }
        initializer { FavoritesViewModel(natureApplication().container.repository) }
    }
}

private fun CreationExtras.natureApplication(): NatureApplication =
    this[AndroidViewModelFactory.APPLICATION_KEY] as NatureApplication
