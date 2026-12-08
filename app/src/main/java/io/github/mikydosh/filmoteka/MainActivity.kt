package io.github.mikydosh.filmoteka

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.github.mikydosh.filmoteka.core.navigation.FilmotekaApp
import io.github.mikydosh.filmoteka.ui.theme.FilmotekaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FilmotekaTheme {
                FilmotekaApp()
            }
        }
    }
}