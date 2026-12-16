package com.additionalany.app.data.remote

import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Path

interface GithubApiService {
    @GET("repos/{owner}/{repo}/releases/latest")
    suspend fun getLatestRelease(
        @Path("owner") owner: String = "YazdanCsm",
        @Path("repo") repo: String = "ADDITIONAL-ANY-CD"
    ): GithubRelease
}

@Serializable
data class GithubRelease(
    val tag_name: String,
    val html_url: String,
    val name: String? = null
)
