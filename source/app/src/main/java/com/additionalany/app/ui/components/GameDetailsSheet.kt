package com.additionalany.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.additionalany.app.R
import com.additionalany.app.data.model.Game
import com.additionalany.app.data.model.GameDetails

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameDetailsSheet(
    game: Game,
    details: GameDetails?,
    onDismiss: () -> Unit,
    onClaim: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.padding(16.dp)) {
            Text(game.title, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))

            if (details == null) {
                Text(stringResource(R.string.details_unavailable), style = MaterialTheme.typography.bodyMedium)
            } else {
                if (details.screenshots.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(details.screenshots) { url ->
                            AsyncImage(
                                model = url,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(width = 220.dp, height = 124.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
                Text(details.description, style = MaterialTheme.typography.bodyMedium)
                if (details.genres.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(details.genres) { label ->
                            AssistChip(onClick = {}, label = { Text(label) })
                        }
                    }
                }
                details.minimumRequirements?.let { reqs ->
                    Spacer(Modifier.height(12.dp))
                    Text(stringResource(R.string.min_requirements), style = MaterialTheme.typography.titleMedium)
                    Text(reqs, style = MaterialTheme.typography.bodySmall)
                }
            }

            Spacer(Modifier.height(16.dp))
            Button(onClick = onClaim, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.claim_game))
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
