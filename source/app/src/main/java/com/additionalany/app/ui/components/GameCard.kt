package com.additionalany.app.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.additionalany.app.R
import com.additionalany.app.data.model.Game
import com.additionalany.app.data.model.Store
import com.additionalany.app.ui.theme.EpicBlue
import com.additionalany.app.ui.theme.GogPurple
import com.additionalany.app.ui.theme.SteamNavy

@Composable
fun GameCard(
    game: Game,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Box {
            AsyncImage(
                model = game.coverUrl,
                contentDescription = game.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                contentScale = ContentScale.Crop
            )
            StoreBadge(
                store = game.store,
                modifier = Modifier.align(Alignment.TopStart).padding(8.dp)
            )
            AssistChip(
                onClick = {},
                enabled = false,
                label = { Text(stringResource(if (game.isUpcoming) R.string.badge_upcoming else R.string.badge_free)) },
                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
            )
        }
        Column(Modifier.padding(12.dp)) {
            Text(game.title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                game.originalPrice?.let { price ->
                    Text(
                        text = price,
                        style = MaterialTheme.typography.bodyMedium.copy(textDecoration = TextDecoration.LineThrough),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(8.dp))
                }
                val endDate = game.endDate
                if (endDate != null) {
                    val hoursLeft = (endDate - System.currentTimeMillis()) / 3_600_000
                    if (hoursLeft in 0..24) {
                        Icon(Icons.Filled.AccessTime, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        CountdownTimer(endTimeMillis = endDate)
                    }
                }
            }
        }
    }
}

@Composable
fun StoreBadge(store: Store, modifier: Modifier = Modifier) {
    val (label, color) = when (store) {
        Store.EPIC -> "Epic" to EpicBlue
        Store.STEAM -> "Steam" to SteamNavy
        Store.GOG -> "GOG" to GogPurple
    }
    Surface(color = color, shape = RoundedCornerShape(8.dp), modifier = modifier) {
        Text(
            text = label,
            color = Color.White,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
