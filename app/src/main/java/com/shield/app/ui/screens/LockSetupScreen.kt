package com.shield.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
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
fun LockSetupScreen(state: MainViewModel.UiState, onActivate: (Int) -> Unit, onBack: () -> Unit) {
    var daysText by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    Scaffold(topBar = {
        TopAppBar(title = { Text(stringResource(R.string.lock_setup_title)) },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, null) } })
    }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp)) {
            if (state.isLocked) {
                Card(shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary),
                    modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(stringResource(R.string.lock_active_now), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSecondary)
                        Spacer(Modifier.height(8.dp))
                        Text("الوقت المتبقي: ${state.remainingText}", color = MaterialTheme.colorScheme.onSecondary)
                        Text("تنتهي في: ${state.endTimeText}", color = MaterialTheme.colorScheme.onSecondary)
                    }
                }
                Spacer(Modifier.height(20.dp))
                Text(stringResource(R.string.lock_setup_desc), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                Icon(Icons.Filled.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(80.dp).align(Alignment.CenterHorizontally))
                Spacer(Modifier.height(16.dp))
                Text(stringResource(R.string.lock_setup_desc), style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                Spacer(Modifier.height(24.dp))
                OutlinedTextField(value = daysText,
                    onValueChange = { s -> daysText = s.filter { it.isDigit() }.take(3) },
                    label = { Text(stringResource(R.string.lock_days_hint)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1, 3, 7, 30, 90).forEach { d ->
                        OutlinedButton(onClick = { daysText = d.toString() }, modifier = Modifier.weight(1f)) { Text("$d") }
                    }
                }
                Spacer(Modifier.height(12.dp))
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                Spacer(Modifier.height(16.dp))
                Button(onClick = {
                    val days = daysText.toIntOrNull()
                    if (days == null || days !in 1..365) error = "Invalid"
                    else { error = null; onActivate(days) }
                }, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().height(56.dp)) {
                    Icon(Icons.Filled.Lock, null); Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.lock_btn_activate), style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}
