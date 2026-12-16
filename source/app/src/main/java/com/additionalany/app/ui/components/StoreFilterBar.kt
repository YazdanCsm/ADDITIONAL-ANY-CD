package com.additionalany.app.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.additionalany.app.data.model.Store

/** Always visible -- toggling every store off still leaves this bar on
 * screen, which is what the original app's "dead end" fix was about. */
@Composable
fun StoreFilterBar(
    enabledStores: Set<Store>,
    onToggle: (Store, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Store.entries.forEach { store ->
            val selected = store in enabledStores
            FilterChip(
                selected = selected,
                onClick = { onToggle(store, !selected) },
                label = { Text(store.name) }
            )
        }
    }
}
