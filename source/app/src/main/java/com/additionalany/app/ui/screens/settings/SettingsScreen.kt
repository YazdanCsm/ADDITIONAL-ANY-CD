package com.additionalany.app.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.additionalany.app.R
import com.additionalany.app.data.local.AppLanguage
import com.additionalany.app.data.local.AppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            SettingsSection(stringResource(R.string.section_appearance)) {
                AppTheme.entries.forEach { theme ->
                    SettingsRadioRow(
                        label = stringResource(
                            when (theme) {
                                AppTheme.SYSTEM -> R.string.theme_system
                                AppTheme.DARK -> R.string.theme_dark
                                AppTheme.LIGHT -> R.string.theme_light
                            }
                        ),
                        selected = state.theme == theme,
                        onSelect = { viewModel.setTheme(theme) }
                    )
                }
            }

            SettingsSection(stringResource(R.string.section_language)) {
                AppLanguage.entries.forEach { lang ->
                    SettingsRadioRow(
                        label = stringResource(if (lang == AppLanguage.FA) R.string.lang_fa else R.string.lang_en),
                        selected = state.language == lang,
                        onSelect = { viewModel.setLanguage(lang) }
                    )
                }
            }

            SettingsSection(stringResource(R.string.section_notifications)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(stringResource(R.string.last_chance_toggle))
                    Switch(
                        checked = state.lastChanceNotifs,
                        onCheckedChange = { viewModel.setLastChanceNotifs(it) }
                    )
                }
            }

            SettingsSection(stringResource(R.string.section_refresh)) {
                listOf(1, 6, 12).forEach { hours ->
                    SettingsRadioRow(
                        label = stringResource(R.string.refresh_every, hours),
                        selected = state.refreshIntervalHours == hours,
                        onSelect = { viewModel.setRefreshInterval(hours) }
                    )
                }
            }

            SettingsSection(stringResource(R.string.section_about)) {
                Button(onClick = { viewModel.checkForUpdate() }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.check_update))
                }
                Spacer(Modifier.height(8.dp))
                when (val update = state.updateState) {
                    is UpdateCheckState.Idle -> {}
                    is UpdateCheckState.Checking -> Text(stringResource(R.string.checking_update))
                    is UpdateCheckState.Success -> Text(stringResource(R.string.latest_version, update.tag))
                    is UpdateCheckState.Failed -> Text(stringResource(R.string.update_check_failed))
                }
            }
        }
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable () -> Unit) {
    Column {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        content()
    }
}

@Composable
private fun SettingsRadioRow(label: String, selected: Boolean, onSelect: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        RadioButton(selected = selected, onClick = onSelect)
        Spacer(Modifier.width(8.dp))
        Text(label)
    }
}
