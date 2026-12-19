package io.github.mikydosh.filmoteka.data

import io.github.mikydosh.filmoteka.data.remote.TmdbApi
import io.github.mikydosh.filmoteka.data.remote.toMediaItem
import io.github.mikydosh.filmoteka.model.Category
import io.github.mikydosh.filmoteka.model.MediaItem
import io.github.mikydosh.filmoteka.model.MediaType

class MediaRepository(private val api: TmdbApi) {

    suspend fun loadPage(type: MediaType, category: Category, page: Int = 1): List<MediaItem> =
        api.getList(type.path, category.path(type), page, "cs-CZ")
            .results
            .map { it.toMediaItem(type) }
}