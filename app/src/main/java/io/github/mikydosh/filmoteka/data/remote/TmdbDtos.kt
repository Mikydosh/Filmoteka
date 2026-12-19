package io.github.mikydosh.filmoteka.data.remote

import io.github.mikydosh.filmoteka.model.MediaItem
import io.github.mikydosh.filmoteka.model.MediaType
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Odpověď TMDB na seznam (jedna stránka)
@Serializable
data class PageDto(
    val page: Int = 1,
    val results: List<MediaDto> = emptyList(),
    @SerialName("total_pages") val totalPages: Int = 1,
)

// Jeden film NEBO seriál. Film má title/release_date, seriál name/first_air_date.
@Serializable
data class MediaDto(
    val id: Int,
    val title: String? = null, // film
    val name: String? = null,  // serial
    val overview: String = "",
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("release_date") val releaseDate: String? = null, // film
    @SerialName("first_air_date") val firstAirDate: String? = null, // serial
    @SerialName("vote_average") val voteAverage: Double = 0.0,
)

fun MediaDto.toMediaItem(type: MediaType) = MediaItem(
    id = id,
    type = type,
    title = title ?: name ?: "",
    overview = overview,
    posterPath = posterPath,
    releaseDate = releaseDate ?: firstAirDate,
    rating = voteAverage,
)