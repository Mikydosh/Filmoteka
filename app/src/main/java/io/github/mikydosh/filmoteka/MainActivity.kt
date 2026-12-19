package io.github.mikydosh.filmoteka

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.mikydosh.filmoteka.core.AppViewModelFactory
import io.github.mikydosh.filmoteka.core.navigation.FilmotekaApp
import io.github.mikydosh.filmoteka.model.ThemeMode
import io.github.mikydosh.filmoteka.settings.SettingsViewModel
import io.github.mikydosh.filmoteka.ui.theme.FilmotekaTheme

class MainActivity : ComponentActivity() {

    private val settingsViewModel: SettingsViewModel by viewModels { AppViewModelFactory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by settingsViewModel.uiState.collectAsStateWithLifecycle()

            val darkTheme = when (settings.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            FilmotekaTheme(darkTheme = darkTheme, dynamicColor = settings.dynamicColor) {
                FilmotekaApp()
            }
        }
    }
}