package com.additionalany.app.ui.screens.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.additionalany.app.data.local.AppLanguage
import com.additionalany.app.data.local.AppTheme
import com.additionalany.app.data.local.PreferencesManager
import com.additionalany.app.data.remote.NetworkModule
import com.additionalany.app.notification.WorkScheduler
import com.additionalany.app.util.LocaleHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class UpdateCheckState {
    data object Idle : UpdateCheckState()
    data object Checking : UpdateCheckState()
    data class Success(val tag: String) : UpdateCheckState()
    data object Failed : UpdateCheckState()
}

data class SettingsUiState(
    val theme: AppTheme = AppTheme.SYSTEM,
    val language: AppLanguage = AppLanguage.FA,
    val lastChanceNotifs: Boolean = true,
    val refreshIntervalHours: Int = 6,
    val updateState: UpdateCheckState = UpdateCheckState.Idle
)

private data class Prefs4(
    val theme: AppTheme,
    val language: AppLanguage,
    val lastChance: Boolean,
    val interval: Int
)

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = PreferencesManager(application)
    private val updateState = MutableStateFlow<UpdateCheckState>(UpdateCheckState.Idle)

    private val base = combine(
        prefs.theme, prefs.language, prefs.lastChanceNotifsEnabled, prefs.refreshIntervalHours
    ) { theme, language, lastChance, interval -> Prefs4(theme, language, lastChance, interval) }

    val uiState: StateFlow<SettingsUiState> = combine(base, updateState) { p, update ->
        SettingsUiState(p.theme, p.language, p.lastChance, p.interval, update)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SettingsUiState())

    fun setTheme(theme: AppTheme) = viewModelScope.launch { prefs.setTheme(theme) }

    fun setLanguage(language: AppLanguage) = viewModelScope.launch {
        prefs.setLanguage(language)
        LocaleHelper.apply(language)
    }

    fun setLastChanceNotifs(enabled: Boolean) = viewModelScope.launch { prefs.setLastChanceNotifs(enabled) }

    fun setRefreshInterval(hours: Int) = viewModelScope.launch {
        prefs.setRefreshIntervalHours(hours)
        WorkScheduler.schedule(getApplication(), hours)
    }

    fun checkForUpdate() = viewModelScope.launch {
        updateState.value = UpdateCheckState.Checking
        updateState.value = try {
            val release = NetworkModule.githubApi.getLatestRelease()
            UpdateCheckState.Success(release.tag_name)
        } catch (e: Exception) {
            UpdateCheckState.Failed
        }
    }
}
