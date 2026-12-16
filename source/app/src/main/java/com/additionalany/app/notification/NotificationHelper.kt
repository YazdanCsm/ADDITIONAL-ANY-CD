package com.additionalany.app.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.app.NotificationCompat
import com.additionalany.app.R
import com.additionalany.app.data.model.Game

object NotificationHelper {
    const val CHANNEL_NEW_GAME = "new_game"
    const val CHANNEL_LAST_CHANCE = "last_chance"

    fun createChannels(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_NEW_GAME,
                context.getString(R.string.channel_new_game_name),
                NotificationManager.IMPORTANCE_DEFAULT
            )
        )
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_LAST_CHANCE,
                context.getString(R.string.channel_last_chance_name),
                NotificationManager.IMPORTANCE_HIGH
            )
        )
    }

    fun notifyNewGame(context: Context, game: Game, notificationId: Int): Boolean =
        notify(
            context, CHANNEL_NEW_GAME, notificationId,
            title = context.getString(R.string.notif_new_game_title),
            text = game.title,
            url = game.storeUrl
        )

    fun notifyLastChance(context: Context, game: Game, notificationId: Int): Boolean =
        notify(
            context, CHANNEL_LAST_CHANCE, notificationId,
            title = context.getString(R.string.notif_last_chance_title),
            text = context.getString(R.string.notif_last_chance_text, game.title),
            url = game.storeUrl
        )

    private fun notify(context: Context, channel: String, id: Int, title: String, text: String, url: String): Boolean {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return false
        if (!manager.areNotificationsEnabled()) return false

        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        val pendingIntent = PendingIntent.getActivity(
            context, id, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notification = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        return try {
            manager.notify(id, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }
}
