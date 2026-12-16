package com.additionalany.app.data.remote

import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Query

interface SteamApiService {
    // Official, unauthenticated storefront endpoint. We scan the "specials"
    // bucket for items whose final_price is 0 to find temporarily-free games
    // -- Steam has no single dedicated "free promotions" feed like Epic does.
    @GET("api/featuredcategories")
    suspend fun getFeatured(
        @Query("cc") countryCode: String = "us",
        @Query("l") language: String = "english"
    ): SteamFeaturedResponse

    @GET("api/appdetails")
    suspend fun getAppDetails(
        @Query("appids") appId: String,
        @Query("cc") countryCode: String = "us",
        @Query("l") language: String = "english"
    ): Map<String, SteamAppDetailsWrapper>
}

@Serializable data class SteamFeaturedResponse(val specials: SteamSpecials? = null)
@Serializable data class SteamSpecials(val items: List<SteamSpecialItem> = emptyList())
@Serializable
data class SteamSpecialItem(
    val id: Int,
    val name: String,
    val header_image: String,
    val discount_percent: Int = 0,
    val original_price: Int? = null,
    val final_price: Int? = null
)

@Serializable data class SteamAppDetailsWrapper(val success: Boolean, val data: SteamAppData? = null)
@Serializable
data class SteamAppData(
    val name: String,
    val short_description: String? = null,
    val screenshots: List<SteamScreenshot> = emptyList(),
    val genres: List<SteamGenre> = emptyList(),
    val categories: List<SteamGenre> = emptyList(),
    val pc_requirements: SteamRequirements? = null
)
@Serializable data class SteamScreenshot(val path_full: String)
@Serializable data class SteamGenre(val description: String)
@Serializable data class SteamRequirements(val minimum: String? = null)
