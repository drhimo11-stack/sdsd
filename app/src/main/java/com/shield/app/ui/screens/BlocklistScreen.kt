package com.shield.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.shield.app.R
import com.shield.app.blocklist.BlocklistDatabase
import com.shield.app.blocklist.BlocklistItem
import com.shield.app.blocklist.WhitelistItem
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlocklistScreen(
    onAdd: suspend (String) -> Boolean,
    onRemove: suspend (String) -> Unit,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var newPattern by remember { mutableStateOf("") }
    var items by remember { mutableStateOf<List<BlocklistItem>>(emptyList()) }

    LaunchedEffect(Unit) {
        BlocklistDatabase.get(androidx.compose.ui.platform.LocalContext.current).blocklistDao().observeAll().collect {
            items = it
        }
    }

    Scaffold(topBar = {
        TopAppBar(title = { Text(stringResource(R.string.blocklist_title)) },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, null) } })
    }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp)) {
            Text(stringResource(R.string.blocklist_add_keyword), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = newPattern,
                    onValueChange = { newPattern = it },
                    placeholder = { Text(stringResource(R.string.blocklist_add_hint)) },
                    singleLine = true, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(8.dp))
                Button(onClick = {
                    scope.launch {
                        if (onAdd(newPattern)) newPattern = ""
                    }
                }) { Text(stringResource(R.string.blocklist_btn_add)) }
            }
            Spacer(Modifier.height(24.dp))
            if (items.isEmpty()) {
                Text(stringResource(R.string.blocklist_empty), color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                items.forEach { item ->
                    Card(shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(item.pattern, modifier = Modifier.weight(1f))
                            IconButton(onClick = { scope.launch { onRemove(item.pattern) } }) {
                                Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WhitelistScreen(
    onAdd: suspend (String) -> Boolean,
    onRemove: suspend (String) -> Unit,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var newPattern by remember { mutableStateOf("") }
    var items by remember { mutableStateOf<List<WhitelistItem>>(emptyList()) }

    LaunchedEffect(Unit) {
        BlocklistDatabase.get(androidx.compose.ui.platform.LocalContext.current).whitelistDao().observeAll().collect {
            items = it
        }
    }

    Scaffold(topBar = {
        TopAppBar(title = { Text(stringResource(R.string.whitelist_title)) },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, null) } })
    }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp)) {
            Text(stringResource(R.string.whitelist_desc), style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = newPattern,
                    onValueChange = { newPattern = it },
                    placeholder = { Text(stringResource(R.string.whitelist_add_hint)) },
                    singleLine = true, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(8.dp))
                Button(onClick = {
                    scope.launch { if (onAdd(newPattern)) newPattern = "" }
                }) { Text(stringResource(R.string.blocklist_btn_add)) }
            }
            Spacer(Modifier.height(16.dp))
            items.forEach { item ->
                Card(shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(item.pattern, modifier = Modifier.weight(1f))
                        IconButton(onClick = { scope.launch { onRemove(item.pattern) } }) {
                            Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}
