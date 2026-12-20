package io.github.mikydosh.filmoteka

import android.app.Application
import io.github.mikydosh.filmoteka.data.MediaRepository
import io.github.mikydosh.filmoteka.data.SettingsRepository
import io.github.mikydosh.filmoteka.data.remote.createTmdbApi

class FilmotekaApplication : Application() {

    // Společné věci celé aplikace
    val settingsRepository by lazy { SettingsRepository(this) }
    val mediaRepository by lazy { MediaRepository(createTmdbApi()) }
}