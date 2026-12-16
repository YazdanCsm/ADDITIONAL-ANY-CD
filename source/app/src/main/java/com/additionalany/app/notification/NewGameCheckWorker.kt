package com.additionalany.app.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.additionalany.app.data.local.PreferencesManager
import com.additionalany.app.data.repository.GamesRepository
import com.additionalany.app.data.repository.StoreResult
import kotlinx.coroutines.flow.first

/** Runs on the interval chosen in Settings (1 / 6 / 12h). Posts a "new
 * game" notification for anything not seen before, and a "last chance"
 * notification for anything ending within 24h (if that toggle is on). */
class NewGameCheckWorker(appContext: Context, params: WorkerParameters) :
    CoroutineWorker(appContext, params) {

    private val repository = GamesRepository()
    private val prefs = PreferencesManager(appContext)

    override suspend fun doWork(): Result {
        return try {
            val results = repository.fetchAll()
            val games = results.filterIsInstance<StoreResult.Success>().flatMap { it.games }
            val seen = prefs.seenGameIds.first()
            val lastChanceEnabled = prefs.lastChanceNotifsEnabled.first()

            var notifId = (System.currentTimeMillis() % 100000).toInt()
            games.forEach { game ->
                if (game.id !in seen) {
                    NotificationHelper.notifyNewGame(applicationContext, game, notifId++)
                }
                val endDate = game.endDate
                if (lastChanceEnabled && endDate != null) {
                    val hoursLeft = (endDate - System.currentTimeMillis()) / 3_600_000
                    if (hoursLeft in 0..24) {
                        NotificationHelper.notifyLastChance(applicationContext, game, notifId++)
                    }
                }
            }
            prefs.markSeen(games.map { it.id }.toSet())
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
