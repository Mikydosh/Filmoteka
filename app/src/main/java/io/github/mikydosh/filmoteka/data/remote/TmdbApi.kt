package io.github.mikydosh.filmoteka.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TmdbApi {
    // Např. movie/popular, tv/top_rated, tv/on_the_air
    @GET("{type}/{category}")
    suspend fun getList(
        @Path("type") type: String,
        @Path("category") category: String,
        @Query("page") page: Int,
        @Query("language") language: String,
    ): PageDto
}