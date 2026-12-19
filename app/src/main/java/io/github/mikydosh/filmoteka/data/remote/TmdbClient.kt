package io.github.mikydosh.filmoteka.data.remote

import io.github.mikydosh.filmoteka.BuildConfig
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

fun createTmdbApi(): TmdbApi {
    // Ke každému požadavku přidá token
    val client = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .header("Authorization", "Bearer ${BuildConfig.TMDB_TOKEN}")
                .build()
            chain.proceed(request)
        }
        .build()

    // ignoreUnknownKeys: TMDB posílá spoustu polí, která nepotřebujeme
    val json = Json { ignoreUnknownKeys = true }

    return Retrofit.Builder()
        .baseUrl("https://api.themoviedb.org/3/")
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(TmdbApi::class.java)
}