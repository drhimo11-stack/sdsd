package com.shield.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.shield.app.R
import com.shield.app.ui.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: MainViewModel.UiState,
    onBack: () -> Unit,
    onOpenAdminSettings: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onToggleYtShorts: (Boolean) -> Unit,
    onToggleIgReels: (Boolean) -> Unit,
    onToggleIgSearch: (Boolean) -> Unit,
    onToggleTelegram: (Boolean) -> Unit,
    onToggleSnapchat: (Boolean) -> Unit,
    onToggleWhatsapp: (Boolean) -> Unit,
    onToggleImageSearch: (Boolean) -> Unit,
    onToggleUnsupportedBrowsers: (Boolean) -> Unit,
    onToggleAutoNewApps: (Boolean) -> Unit,
    onToggleBlockedNotif: (Boolean) -> Unit,
    onToggleDailyQuote: (Boolean) -> Unit,
    onToggleFingerprint: (Boolean) -> Unit,
    onCustomMessageChange: (String) -> Unit,
    onCountdownChange: (Int) -> Unit,
    onRedirectUrlChange: (String) -> Unit
) {
    val s = state.settings
    Scaffold(topBar = {
        TopAppBar(title = { Text(stringResource(R.string.settings_title)) },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, null) } })
    }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp)) {

            SectionCard(stringResource(R.string.settings_protection)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(if (state.isAdminEnabled) stringResource(R.string.settings_admin_enabled)
                              else stringResource(R.string.settings_admin_disabled), style = MaterialTheme.typography.bodyLarge)
                    }
                    Switch(checked = state.isAdminEnabled, onCheckedChange = { if (it) onOpenAdminSettings() })
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = onOpenAdminSettings, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.settings_admin_open))
                }
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (state.isAccessibilityEnabled) stringResource(R.string.settings_accessibility_enabled)
                          else stringResource(R.string.settings_accessibility_disabled),
                        style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Switch(checked = state.isAccessibilityEnabled, onCheckedChange = { onOpenAccessibilitySettings() })
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = onOpenAccessibilitySettings, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.settings_accessibility_open))
                }
            }
            Spacer(Modifier.height(16.dp))

            SectionCard("حجب المحتوى") {
                ToggleRow(stringResource(R.string.settings_block_yt_shorts), "", s.blockYtShorts, onToggleYtShorts)
                ToggleRow(stringResource(R.string.settings_block_ig_reels), "", s.blockIgReels, onToggleIgReels)
                ToggleRow(stringResource(R.string.settings_block_ig_search), "", s.blockIgSearch, onToggleIgSearch)
                ToggleRow(stringResource(R.string.settings_block_telegram_search), "", s.blockTelegramSearch, onToggleTelegram)
                ToggleRow(stringResource(R.string.settings_block_snapchat_stories), "", s.blockSnapchatStories, onToggleSnapchat)
                ToggleRow(stringResource(R.string.settings_block_whatsapp_channels), "", s.blockWhatsappChannels, onToggleWhatsapp)
                ToggleRow(stringResource(R.string.settings_block_image_search), "", s.blockImageSearch, onToggleImageSearch)
                ToggleRow(stringResource(R.string.settings_block_unsupported_browsers), "", s.blockUnsupportedBrowsers, onToggleUnsupportedBrowsers)
                ToggleRow(stringResource(R.string.settings_auto_block_new_apps), "", s.autoBlockNewApps, onToggleAutoNewApps)
            }
            Spacer(Modifier.height(16.dp))

            SectionCard("شاشة الحجب") {
                Text(stringResource(R.string.settings_custom_message), style = MaterialTheme.typography.bodyLarge)
                OutlinedTextField(value = s.customMessage, onValueChange = onCustomMessageChange,
                    placeholder = { Text(stringResource(R.string.settings_custom_message_hint)) },
                    modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(12.dp))
                Text(stringResource(R.string.settings_countdown), style = MaterialTheme.typography.bodyLarge)
                Text(stringResource(R.string.settings_countdown_desc), style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedTextField(value = s.countdownSeconds.toString(),
                    onValueChange = { v -> v.toIntOrNull()?.let(onCountdownChange) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(12.dp))
                Text(stringResource(R.string.settings_redirect_url), style = MaterialTheme.typography.bodyLarge)
                OutlinedTextField(value = s.redirectUrl, onValueChange = onRedirectUrlChange,
                    placeholder = { Text(stringResource(R.string.settings_redirect_url_hint)) },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
            }
            Spacer(Modifier.height(16.dp))

            SectionCard("الإشعارات والأمان") {
                ToggleRow(stringResource(R.string.settings_show_blocked_notifications), "", s.showBlockedNotifications, onToggleBlockedNotif)
                ToggleRow(stringResource(R.string.settings_show_daily_quote), "", s.showDailyQuote, onToggleDailyQuote)
                ToggleRow(stringResource(R.string.settings_fingerprint), stringResource(R.string.settings_fingerprint_desc), s.fingerprintEnabled, onToggleFingerprint)
            }
            Spacer(Modifier.height(24.dp))
            Text(stringResource(R.string.app_version), style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Text(stringResource(R.string.settings_about_text), style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun ToggleRow(label: String, sub: String, checked: Boolean, onCheck: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            if (sub.isNotEmpty()) Text(sub, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onCheck)
    }
}
