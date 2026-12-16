package com.additionalany.app.data.remote

import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Query

interface GogApiService {
    // GOG has no official "free games" API at all. This hits GOG's own
    // storefront filter endpoint and looks for 100%-off items. Of the three
    // integrations this is the least stable -- check it periodically.
    @GET("games/ajax/filtered")
    suspend fun getDiscounted(
        @Query("mediaType") mediaType: String = "game",
        @Query("price") price: String = "discounted",
        @Query("discounted") discounted: Int = 1,
        @Query("page") page: Int = 1
    ): GogResponse
}

@Serializable data class GogResponse(val products: List<GogProduct> = emptyList())
@Serializable
data class GogProduct(
    val id: Long,
    val title: String,
    val image: String,
    val url: String,
    val price: GogPrice? = null
)
@Serializable
data class GogPrice(
    val finalAmount: String,
    val baseAmount: String,
    val discountPercentage: Int = 0
)
