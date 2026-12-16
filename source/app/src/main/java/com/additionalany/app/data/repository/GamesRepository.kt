package com.additionalany.app.data.repository

import com.additionalany.app.data.model.Game
import com.additionalany.app.data.model.GameDetails
import com.additionalany.app.data.model.Store
import com.additionalany.app.data.remote.NetworkModule
import com.additionalany.app.util.stripHtml
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

sealed class StoreResult {
    data class Success(val store: Store, val games: List<Game>) : StoreResult()
    data class Blocked(val store: Store, val code: Int) : StoreResult()
    data class Failed(val store: Store, val message: String) : StoreResult()
}

class GamesRepository {

    private val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }

    suspend fun fetchAll(): List<StoreResult> = coroutineScope {
        val epic = async { fetchEpic() }
        val steam = async { fetchSteam() }
        val gog = async { fetchGog() }
        listOf(epic.await(), steam.await(), gog.await())
    }

    private suspend fun fetchEpic(): StoreResult = withContext(Dispatchers.IO) {
        try {
            val response = NetworkModule.epicApi.getFreeGames()
            val games = response.data.Catalog.searchStore.elements.mapNotNull { el ->
                val activeOffer = el.promotions?.promotionalOffers?.firstOrNull()?.promotionalOffers?.firstOrNull()
                val upcomingOffer = el.promotions?.upcomingPromotionalOffers?.firstOrNull()?.promotionalOffers?.firstOrNull()
                val offer = activeOffer ?: upcomingOffer ?: return@mapNotNull null

                val isCurrentlyFree = el.price?.totalPrice?.discountPrice == 0L
                if (activeOffer != null && !isCurrentlyFree) return@mapNotNull null

                val slug = el.offerMappings?.firstOrNull()?.pageSlug ?: el.productSlug ?: el.id
                Game(
                    id = el.id,
                    store = Store.EPIC,
                    title = el.title,
                    coverUrl = el.keyImages.firstOrNull { it.type == "OfferImageWide" }?.url
                        ?: el.keyImages.firstOrNull { it.type == "Thumbnail" }?.url
                        ?: el.keyImages.firstOrNull()?.url.orEmpty(),
                    storeUrl = "https://store.epicgames.com/p/$slug",
                    originalPrice = el.price?.totalPrice?.fmtPrice?.originalPrice,
                    startDate = runCatching { isoFormat.parse(offer.startDate)?.time }.getOrNull(),
                    endDate = runCatching { isoFormat.parse(offer.endDate)?.time }.getOrNull(),
                    isUpcoming = activeOffer == null
                )
            }
            StoreResult.Success(Store.EPIC, games)
        } catch (e: HttpException) {
            if (e.code() == 403 || e.code() == 451) StoreResult.Blocked(Store.EPIC, e.code())
            else StoreResult.Failed(Store.EPIC, e.message())
        } catch (e: Exception) {
            StoreResult.Failed(Store.EPIC, e.message ?: "unknown error")
        }
    }

    private suspend fun fetchSteam(): StoreResult = withContext(Dispatchers.IO) {
        try {
            val featured = NetworkModule.steamApi.getFeatured()
            val games = featured.specials?.items.orEmpty()
                .filter { it.final_price == 0 && it.discount_percent >= 100 }
                .map { item ->
                    Game(
                        id = item.id.toString(),
                        store = Store.STEAM,
                        title = item.name,
                        coverUrl = item.header_image,
                        storeUrl = "https://store.steampowered.com/app/${item.id}",
                        originalPrice = item.original_price?.let { "$%.2f".format(it / 100.0) },
                        startDate = null,
                        endDate = null // this endpoint doesn't expose a promo end-time
                    )
                }
            StoreResult.Success(Store.STEAM, games)
        } catch (e: HttpException) {
            if (e.code() == 403 || e.code() == 451) StoreResult.Blocked(Store.STEAM, e.code())
            else StoreResult.Failed(Store.STEAM, e.message())
        } catch (e: Exception) {
            StoreResult.Failed(Store.STEAM, e.message ?: "unknown error")
        }
    }

    private suspend fun fetchGog(): StoreResult = withContext(Dispatchers.IO) {
        try {
            val response = NetworkModule.gogApi.getDiscounted()
            val games = response.products
                .filter { it.price?.discountPercentage == 100 }
                .map { p ->
                    Game(
                        id = p.id.toString(),
                        store = Store.GOG,
                        title = p.title,
                        coverUrl = "https:${p.image}.jpg",
                        storeUrl = "https://www.gog.com${p.url}",
                        originalPrice = p.price?.baseAmount,
                        startDate = null,
                        endDate = null
                    )
                }
            StoreResult.Success(Store.GOG, games)
        } catch (e: HttpException) {
            if (e.code() == 403 || e.code() == 451) StoreResult.Blocked(Store.GOG, e.code())
            else StoreResult.Failed(Store.GOG, e.message())
        } catch (e: Exception) {
            StoreResult.Failed(Store.GOG, e.message ?: "unknown error")
        }
    }

    /** Only Steam titles get enrichment for now -- matches the original
     * app's documented limitation that GOG/Epic don't expose this data. */
    suspend fun fetchDetails(game: Game): GameDetails? = withContext(Dispatchers.IO) {
        if (game.store != Store.STEAM) return@withContext null
        try {
            val map = NetworkModule.steamApi.getAppDetails(appId = game.id)
            val data = map[game.id]?.data ?: return@withContext null
            GameDetails(
                id = game.id,
                description = data.short_description.orEmpty(),
                screenshots = data.screenshots.map { it.path_full },
                genres = data.genres.map { it.description },
                features = data.categories.map { it.description },
                minimumRequirements = data.pc_requirements?.minimum?.let { stripHtml(it) }
            )
        } catch (e: Exception) {
            null
        }
    }
}
