package com.shield.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.shield.app.R
import com.shield.app.ui.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FocusModeScreen(
    state: MainViewModel.UiState,
    onToggle: (Boolean) -> Unit,
    onStartChange: (Int) -> Unit,
    onEndChange: (Int) -> Unit,
    onBack: () -> Unit
) {
    var startHour by remember { mutableStateOf(state.settings.focusStartMinutes / 60) }
    var endHour by remember { mutableStateOf(state.settings.focusEndMinutes / 60) }
    Scaffold(topBar = {
        TopAppBar(title = { Text(stringResource(R.string.focus_title)) },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, null) } })
    }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp)) {
            Text(stringResource(R.string.focus_desc), style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(24.dp))
            Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Text(stringResource(R.string.focus_title), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        Switch(checked = state.settings.focusEnabled, onCheckedChange = onToggle)
                    }
                    Spacer(Modifier.height(20.dp))
                    Text(stringResource(R.string.focus_start), style = MaterialTheme.typography.bodyLarge)
                    Slider(value = startHour.toFloat(), onValueChange = { startHour = it.toInt(); onStartChange(it.toInt() * 60) },
                        valueRange = 0f..23f, steps = 22)
                    Text("${startHour}:00", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(16.dp))
                    Text(stringResource(R.string.focus_end), style = MaterialTheme.typography.bodyLarge)
                    Slider(value = endHour.toFloat(), onValueChange = { endHour = it.toInt(); onEndChange(it.toInt() * 60) },
                        valueRange = 0f..23f, steps = 22)
                    Text("${endHour}:00", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (state.settings.focusEnabled) {
                        Spacer(Modifier.height(16.dp))
                        Text("وضع التركيز مفعّل: ${startHour}:00 إلى ${endHour}:00", color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}
