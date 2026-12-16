package com.additionalany.app.data.remote

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory

object NetworkModule {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
        .build()

    private fun retrofit(baseUrl: String): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    // NOTE: the Epic and GOG endpoints below are unofficial, community
    // reverse-engineered endpoints (the same ones most open-source free-game
    // trackers use). They are not guaranteed by Epic/GOG and can change
    // without notice -- verify they still respond before shipping.
    val epicApi: EpicApiService by lazy {
        retrofit("https://store-site-backend-static.ak.epicgames.com/").create(EpicApiService::class.java)
    }

    val steamApi: SteamApiService by lazy {
        retrofit("https://store.steampowered.com/").create(SteamApiService::class.java)
    }

    val gogApi: GogApiService by lazy {
        retrofit("https://www.gog.com/").create(GogApiService::class.java)
    }

    val githubApi: GithubApiService by lazy {
        retrofit("https://api.github.com/").create(GithubApiService::class.java)
    }
}
