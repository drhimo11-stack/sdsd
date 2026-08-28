package com.shield.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.shield.app.R
import com.shield.app.ui.MainViewModel

@Composable
fun HomeScreen(
    state: MainViewModel.UiState,
    onActivate: () -> Unit,
    onOpenLock: () -> Unit,
    onOpenFocus: () -> Unit,
    onOpenBlocklist: () -> Unit,
    onOpenWhitelist: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAdmin: () -> Unit,
    onOpenAccessibility: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        // Status header
        Card(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (state.isAccessibilityEnabled) MaterialTheme.colorScheme.primary
                                  else MaterialTheme.colorScheme.error)) {
            Column(modifier = Modifier.fillMaxWidth().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(if (state.isAccessibilityEnabled) Icons.Filled.Shield else Icons.Filled.ShieldMoon,
                    contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(72.dp))
                Spacer(Modifier.height(12.dp))
                Text(stringResource(if (state.isAccessibilityEnabled) R.string.home_status_protected
                                     else R.string.home_status_unprotected),
                    style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onPrimary)
                Spacer(Modifier.height(4.dp))
                Text(stringResource(R.string.app_tagline),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f), textAlign = TextAlign.Center)
            }
        }
        Spacer(Modifier.height(16.dp))
        // Today's blocked
        Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Row(modifier = Modifier.fillMaxWidth().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Block, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(state.blockedToday.toString(), style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.primary)
                    Text(stringResource(R.string.home_blocked_today, state.blockedToday), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        // Lock status
        if (state.isLocked) {
            Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary)) {
                Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondary)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.lock_active_now), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSecondary)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("الوقت المتبقي: ${state.remainingText}", color = MaterialTheme.colorScheme.onSecondary)
                    Text("ينتهي في: ${state.endTimeText}", color = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.85f))
                }
            }
            Spacer(Modifier.height(16.dp))
        }
        // Action buttons grid
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ActionButton(stringResource(R.string.home_btn_lock), Icons.Filled.Lock, onOpenLock, Modifier.weight(1f))
            ActionButton(stringResource(R.string.home_btn_focus), Icons.Filled.Schedule, onOpenFocus, Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ActionButton(stringResource(R.string.home_btn_blocklist), Icons.Filled.Block, onOpenBlocklist, Modifier.weight(1f))
            ActionButton(stringResource(R.string.home_btn_whitelist), Icons.Filled.Check, onOpenWhitelist, Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ActionButton(stringResource(R.string.home_btn_stats), Icons.Filled.BarChart, onOpenStats, Modifier.weight(1f))
            ActionButton(stringResource(R.string.home_btn_settings), Icons.Filled.Settings, onOpenSettings, Modifier.weight(1f))
        }
        Spacer(Modifier.height(20.dp))
        // Setup checklist
        Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("قائمة التحقق", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                ChecklistRow(stringResource(R.string.check_accessibility), state.isAccessibilityEnabled)
                ChecklistRow(stringResource(R.string.check_admin), state.isAdminEnabled)
                ChecklistRow(stringResource(R.string.check_pin), state.isPinSet)
            }
        }
    }
}

@Composable
private fun ActionButton(text: String, icon: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedCard(shape = RoundedCornerShape(12.dp), onClick = onClick, modifier = modifier.height(72.dp)) {
        Row(modifier = Modifier.fillMaxSize().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(8.dp))
            Text(text, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun ChecklistRow(label: String, done: Boolean) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(24.dp).background(
            if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
            shape = RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
            Text(if (done) "✓" else "!", color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.labelMedium)
        }
        Spacer(Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge)
    }
}
