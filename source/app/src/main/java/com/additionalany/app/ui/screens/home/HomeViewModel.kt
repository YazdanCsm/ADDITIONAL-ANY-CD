package com.additionalany.app.ui.screens.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.additionalany.app.data.local.PreferencesManager
import com.additionalany.app.data.model.Game
import com.additionalany.app.data.model.GameDetails
import com.additionalany.app.data.model.Store
import com.additionalany.app.data.repository.GamesRepository
import com.additionalany.app.data.repository.StoreResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val games: List<Game> = emptyList(),
    val enabledStores: Set<Store> = Store.entries.toSet(),
    val blockedStores: Map<Store, Int> = emptyMap(),
    val failedStores: Set<Store> = emptySet()
)

private data class GamesSnapshot(
    val games: List<Game>,
    val enabled: Set<Store>,
    val blockedMap: Map<Store, Int>,
    val failedSet: Set<Store>
)

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GamesRepository()
    private val prefs = PreferencesManager(application)

    private val allGames = MutableStateFlow<List<Game>>(emptyList())
    private val blocked = MutableStateFlow<Map<Store, Int>>(emptyMap())
    private val failed = MutableStateFlow<Set<Store>>(emptySet())
    private val isLoading = MutableStateFlow(true)
    private val isRefreshing = MutableStateFlow(false)

    private val snapshot: kotlinx.coroutines.flow.Flow<GamesSnapshot> = combine(
        allGames, prefs.enabledStores, blocked, failed
    ) { games, enabled, blockedMap, failedSet ->
        GamesSnapshot(games, enabled, blockedMap, failedSet)
    }

    val uiState: StateFlow<HomeUiState> = combine(snapshot, isLoading, isRefreshing) { snap, loading, refreshing ->
        HomeUiState(
            isLoading = loading,
            isRefreshing = refreshing,
            games = snap.games
                .filter { it.store in snap.enabled }
                .sortedWith(compareBy({ it.endDate == null }, { it.endDate ?: Long.MAX_VALUE })),
            enabledStores = snap.enabled,
            blockedStores = snap.blockedMap,
            failedStores = snap.failedSet
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            if (allGames.value.isEmpty()) isLoading.value = true else isRefreshing.value = true

            val results = repository.fetchAll()
            val games = mutableListOf<Game>()
            val blockedMap = mutableMapOf<Store, Int>()
            val failedSet = mutableSetOf<Store>()
            results.forEach { result ->
                when (result) {
                    is StoreResult.Success -> games += result.games
                    is StoreResult.Blocked -> blockedMap[result.store] = result.code
                    is StoreResult.Failed -> failedSet += result.store
                }
            }

            allGames.value = games
            blocked.value = blockedMap
            failed.value = failedSet
            isLoading.value = false
            isRefreshing.value = false
            prefs.markSeen(games.map { it.id }.toSet())
        }
    }

    fun setStoreEnabled(store: Store, enabled: Boolean) {
        viewModelScope.launch { prefs.setStoreEnabled(store, enabled) }
    }

    suspend fun loadDetails(game: Game): GameDetails? = repository.fetchDetails(game)
}
