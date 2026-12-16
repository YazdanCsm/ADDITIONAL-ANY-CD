package com.additionalany.app.widget

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.additionalany.app.R
import com.additionalany.app.data.model.Game
import com.additionalany.app.data.repository.GamesRepository
import com.additionalany.app.data.repository.StoreResult

/** Small home-screen widget: total free-game count + the 3 closest to
 * ending. Kept deliberately text-first/cheap -- it's rendered by the
 * system's remote-views host, not a full Compose surface. */
class SmallWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repository = GamesRepository()
        val games: List<Game> = try {
            repository.fetchAll().filterIsInstance<StoreResult.Success>().flatMap { it.games }
        } catch (e: Exception) {
            emptyList()
        }
        val closestThree = games.filter { it.endDate != null }.sortedBy { it.endDate }.take(3)

        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(Color(0xFF1C1B2E))
                    .padding(12.dp)
            ) {
                Text(
                    text = context.getString(R.string.widget_free_count, games.size),
                    style = TextStyle(color = ColorProvider(Color.White), fontWeight = FontWeight.Bold)
                )
                Spacer(GlanceModifier.height(8.dp))
                if (closestThree.isEmpty()) {
                    Text(
                        text = context.getString(R.string.widget_no_deadline),
                        style = TextStyle(color = ColorProvider(Color.White))
                    )
                } else {
                    closestThree.forEach { game ->
                        Text(
                            text = game.title,
                            style = TextStyle(color = ColorProvider(Color.White)),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
