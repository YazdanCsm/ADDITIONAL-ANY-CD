package com.additionalany.app.ui.screens.home

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.additionalany.app.R
import com.additionalany.app.data.model.Game
import com.additionalany.app.data.model.GameDetails
import com.additionalany.app.ui.components.BlockedStoresBanner
import com.additionalany.app.ui.components.GameCard
import com.additionalany.app.ui.components.GameDetailsSheet
import com.additionalany.app.ui.components.StoreFilterBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onOpenSettings: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var selectedGame by remember { mutableStateOf<Game?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.home_title)) },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Filled.Settings, contentDescription = stringResource(R.string.action_settings))
                    }
                }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding)) {
            StoreFilterBar(
                enabledStores = state.enabledStores,
                onToggle = { store, enabled -> viewModel.setStoreEnabled(store, enabled) }
            )
            BlockedStoresBanner(
                blockedStores = state.blockedStores,
                onRetry = { viewModel.refresh() },
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = { viewModel.refresh() },
                modifier = Modifier.fillMaxSize()
            ) {
                when {
                    state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                    state.games.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(stringResource(R.string.empty_state), modifier = Modifier.padding(32.dp))
                    }
                    else -> LazyColumn(
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(state.games, key = { "${it.store.name}:${it.id}" }) { game ->
                            GameCard(
                                game = game,
                                onClick = { selectedGame = game },
                                modifier = Modifier.animateItem()
                            )
                        }
                    }
                }
            }
        }
    }

    selectedGame?.let { game ->
        var details by remember(game.store, game.id) { mutableStateOf<GameDetails?>(null) }
        LaunchedEffect(game.store, game.id) {
            details = viewModel.loadDetails(game)
        }
        GameDetailsSheet(
            game = game,
            details = details,
            onDismiss = { selectedGame = null },
            onClaim = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(game.storeUrl))) }
        )
    }
}
