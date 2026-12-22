package io.github.mikydosh.filmoteka.model

data class MediaPage(
    val items: List<MediaItem>,
    val totalPages: Int,
)