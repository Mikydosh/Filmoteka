package io.github.mikydosh.filmoteka.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.mikydosh.filmoteka.data.SettingsRepository
import io.github.mikydosh.filmoteka.model.ThemeMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Všechno, co obrazovka Nastavení potřebuje vědět, v jednom objektu
data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = false
)

class SettingsViewModel( private val repository: SettingsRepository ) : ViewModel() {

    // Spojí dva proudy z repozitáře do jednoho stavu pro obrazovku
    val uiState: StateFlow<SettingsUiState> =
        combine(repository.themeMode, repository.dynamicColor) { mode, dynamic ->
            SettingsUiState(themeMode = mode, dynamicColor = dynamic)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    // Akce od uživatele
    fun onThemeModeSelected(mode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun onDynamicColorChanged(enabled: Boolean) {
        viewModelScope.launch { repository.setDynamicColor(enabled) }
    }
}