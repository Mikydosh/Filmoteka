package io.github.mikydosh.filmoteka

import android.app.Application
import io.github.mikydosh.filmoteka.data.SettingsRepository

class FilmotekaApplication : Application() {

    // Společné věci celé aplikace
    val settingsRepository by lazy { SettingsRepository(this) } // lazy = vytvoří se až při prvním použití
}