package com.additionalany.app.data.remote

import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Query

interface EpicApiService {
    @GET("freeGamesPromotions")
    suspend fun getFreeGames(
        @Query("locale") locale: String = "en-US",
        @Query("country") country: String = "US",
        @Query("allowCountries") allowCountries: String = "US"
    ): EpicResponse
}

@Serializable data class EpicResponse(val data: EpicData)
@Serializable data class EpicData(val Catalog: EpicCatalog)
@Serializable data class EpicCatalog(val searchStore: EpicSearchStore)
@Serializable data class EpicSearchStore(val elements: List<EpicElement> = emptyList())

@Serializable
data class EpicElement(
    val title: String,
    val id: String,
    val description: String? = null,
    val keyImages: List<EpicImage> = emptyList(),
    val price: EpicPrice? = null,
    val promotions: EpicPromotions? = null,
    val productSlug: String? = null,
    val offerMappings: List<EpicOfferMapping>? = null
)

@Serializable data class EpicImage(val type: String, val url: String)
@Serializable data class EpicPrice(val totalPrice: EpicTotalPrice)
@Serializable data class EpicTotalPrice(
    val originalPrice: Long = 0,
    val discountPrice: Long = 0,
    val fmtPrice: EpicFmtPrice? = null
)
@Serializable data class EpicFmtPrice(val originalPrice: String, val discountPrice: String)

@Serializable
data class EpicPromotions(
    val promotionalOffers: List<EpicPromoWindow> = emptyList(),
    val upcomingPromotionalOffers: List<EpicPromoWindow> = emptyList()
)
@Serializable data class EpicPromoWindow(val promotionalOffers: List<EpicPromoOffer> = emptyList())
@Serializable data class EpicPromoOffer(
    val startDate: String,
    val endDate: String,
    val discountSetting: EpicDiscountSetting
)
@Serializable data class EpicDiscountSetting(val discountPercentage: Int)
@Serializable data class EpicOfferMapping(val pageSlug: String, val pageType: String)
