package com.additionalany.app.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.additionalany.app.data.model.Store
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "additional_any_prefs")

enum class AppTheme { SYSTEM, DARK, LIGHT }
enum class AppLanguage { FA, EN }

class PreferencesManager(private val context: Context) {

    private object Keys {
        val ENABLED_STORES = stringSetPreferencesKey("enabled_stores")
        val THEME = stringPreferencesKey("theme")
        val LANGUAGE = stringPreferencesKey("language")
        val LAST_CHANCE_NOTIFS = booleanPreferencesKey("last_chance_notifs")
        val REFRESH_INTERVAL_HOURS = intPreferencesKey("refresh_interval_hours")
        val SEEN_GAME_IDS = stringSetPreferencesKey("seen_game_ids")
        val NOTIFICATION_BASELINE_STORES = stringSetPreferencesKey("notification_baseline_stores")
        val NOTIFIED_NEW_GAME_KEYS = stringSetPreferencesKey("notified_new_game_keys")
        val NOTIFIED_LAST_CHANCE_KEYS = stringSetPreferencesKey("notified_last_chance_keys")
    }

    val enabledStores: Flow<Set<Store>> = context.dataStore.data.map { prefs ->
        prefs[Keys.ENABLED_STORES]?.mapNotNull { runCatching { Store.valueOf(it) }.getOrNull() }?.toSet()
            ?: Store.entries.toSet()
    }

    suspend fun setStoreEnabled(store: Store, enabled: Boolean) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.ENABLED_STORES]?.toMutableSet()
                ?: Store.entries.map { it.name }.toMutableSet()
            if (enabled) current.add(store.name) else current.remove(store.name)
            prefs[Keys.ENABLED_STORES] = current
        }
    }

    val theme: Flow<AppTheme> = context.dataStore.data.map { prefs ->
        prefs[Keys.THEME]?.let { runCatching { AppTheme.valueOf(it) }.getOrNull() } ?: AppTheme.SYSTEM
    }

    suspend fun setTheme(theme: AppTheme) {
        context.dataStore.edit { it[Keys.THEME] = theme.name }
    }

    val language: Flow<AppLanguage> = context.dataStore.data.map { prefs ->
        prefs[Keys.LANGUAGE]?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() } ?: AppLanguage.FA
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    val lastChanceNotifsEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.LAST_CHANCE_NOTIFS] ?: true
    }

    suspend fun setLastChanceNotifs(enabled: Boolean) {
        context.dataStore.edit { it[Keys.LAST_CHANCE_NOTIFS] = enabled }
    }

    val refreshIntervalHours: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[Keys.REFRESH_INTERVAL_HOURS] ?: 6
    }

    suspend fun setRefreshIntervalHours(hours: Int) {
        context.dataStore.edit { it[Keys.REFRESH_INTERVAL_HOURS] = hours }
    }

    val notificationBaselineStores: Flow<Set<Store>> = context.dataStore.data.map { prefs ->
        prefs[Keys.NOTIFICATION_BASELINE_STORES]
            ?.mapNotNull { runCatching { Store.valueOf(it) }.getOrNull() }
            ?.toSet()
            ?: emptySet()
    }

    val notifiedNewGameKeys: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[Keys.NOTIFIED_NEW_GAME_KEYS] ?: emptySet()
    }

    val notifiedLastChanceKeys: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[Keys.NOTIFIED_LAST_CHANCE_KEYS] ?: emptySet()
    }

    suspend fun saveNotificationTracking(
        baselineStores: Set<Store>,
        notifiedNewGameKeys: Set<String>,
        notifiedLastChanceKeys: Set<String>
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.NOTIFICATION_BASELINE_STORES] = baselineStores.map { it.name }.toSet()
            prefs[Keys.NOTIFIED_NEW_GAME_KEYS] = notifiedNewGameKeys.toList().takeLast(1000).toSet()
            prefs[Keys.NOTIFIED_LAST_CHANCE_KEYS] = notifiedLastChanceKeys.toList().takeLast(1000).toSet()
        }
    }

    // Retained for compatibility with preferences written by earlier versions.
    val seenGameIds: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[Keys.SEEN_GAME_IDS] ?: emptySet()
    }

    suspend fun markSeen(ids: Set<String>) {
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.SEEN_GAME_IDS] ?: emptySet()) + ids
            prefs[Keys.SEEN_GAME_IDS] = current.toList().takeLast(500).toSet()
        }
    }
}
