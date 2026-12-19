package io.github.mikydosh.filmoteka.model


// Tři záložky na obrazovce. Seriály a filmy se liší v pouze v třetí záložce kategorií "upcoming" / "on the air"
enum class Category(private val moviePath: String, private val tvPath: String) {
    POPULAR("popular", "popular"),
    TOP_RATED("top_rated", "top_rated"),
    UPCOMING("upcoming", "on_the_air");

    fun path(type: MediaType): String =
        if (type == MediaType.MOVIE) moviePath else tvPath
}