package com.additionalany.app.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.additionalany.app.data.local.PreferencesManager
import com.additionalany.app.data.model.Game
import com.additionalany.app.data.repository.GamesRepository
import com.additionalany.app.data.repository.StoreResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first

/**
 * Checks each store independently. The first successful check for a store
 * establishes a baseline instead of notifying users about every offer that
 * was already available when they installed or updated the app.
 */
class NewGameCheckWorker(appContext: Context, params: WorkerParameters) :
    CoroutineWorker(appContext, params) {

    private val repository = GamesRepository()
    private val prefs = PreferencesManager(appContext)

    override suspend fun doWork(): Result {
        return try {
            val results = repository.fetchAll()
            val successfulStores = results.filterIsInstance<StoreResult.Success>()
            if (successfulStores.isEmpty()) return Result.retry()

            val baselineStores = prefs.notificationBaselineStores.first().toMutableSet()
            val notifiedNewGameKeys = prefs.notifiedNewGameKeys.first().toMutableSet()
            val notifiedLastChanceKeys = prefs.notifiedLastChanceKeys.first().toMutableSet()
            val lastChanceEnabled = prefs.lastChanceNotifsEnabled.first()
            val now = System.currentTimeMillis()
            val twentyFourHoursMs = 24L * 60L * 60L * 1000L
            var notificationId = (now % 100_000L).toInt()

            successfulStores.forEach { storeResult ->
                val isFirstSuccessfulCheck = baselineStores.add(storeResult.store)

                storeResult.games.forEach { game ->
                    val gameKey = game.notificationKey()

                    if (isFirstSuccessfulCheck) {
                        // Do not send a flood of "new game" alerts on first run.
                        notifiedNewGameKeys.add(gameKey)
                    } else if (gameKey !in notifiedNewGameKeys) {
                        if (NotificationHelper.notifyNewGame(applicationContext, game, notificationId++)) {
                            notifiedNewGameKeys.add(gameKey)
                        }
                    }

                    val endDate = game.endDate
                    if (lastChanceEnabled && endDate != null) {
                        val remaining = endDate - now
                        val lastChanceKey = gameKey + ":" + endDate
                        if (remaining in 0L..twentyFourHoursMs && lastChanceKey !in notifiedLastChanceKeys) {
                            if (NotificationHelper.notifyLastChance(applicationContext, game, notificationId++)) {
                                notifiedLastChanceKeys.add(lastChanceKey)
                            }
                        }
                    }
                }
            }

            prefs.saveNotificationTracking(
                baselineStores = baselineStores,
                notifiedNewGameKeys = notifiedNewGameKeys,
                notifiedLastChanceKeys = notifiedLastChanceKeys
            )
            Result.success()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.retry()
        }
    }

    private fun Game.notificationKey(): String = store.name + ":" + id
}
