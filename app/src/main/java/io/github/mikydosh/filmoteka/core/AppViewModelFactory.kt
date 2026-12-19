package io.github.mikydosh.filmoteka.core

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.mikydosh.filmoteka.FilmotekaApplication
import io.github.mikydosh.filmoteka.settings.SettingsViewModel

// Návod, jak vyrobit každý ViewModel v aplikaci
val AppViewModelFactory = viewModelFactory {
    initializer { SettingsViewModel(filmotekaApplication().settingsRepository) }
}

private fun CreationExtras.filmotekaApplication(): FilmotekaApplication =
    this[APPLICATION_KEY] as FilmotekaApplication