package com.shield.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.shield.app.R
import com.shield.app.pin.PinManager

@Composable
fun PinVerifyScreen(onVerify: (String) -> PinManager.VerifyResult, onSuccess: () -> Unit) {
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center) {
        Text(stringResource(R.string.pin_verify_title), style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(24.dp))
        OutlinedTextField(value = pin,
            onValueChange = { if (it.length <= 8 && it.all { c -> c.isDigit() }) pin = it },
            label = { Text(stringResource(R.string.pin_verify_title)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Spacer(Modifier.height(24.dp))
        Button(onClick = {
            when (val r = onVerify(pin)) {
                is PinManager.VerifyResult.Ok -> onSuccess()
                is PinManager.VerifyResult.NotSet -> onSuccess()
                is PinManager.VerifyResult.Wrong -> { error = "رمز غير صحيح (${r.remaining})"; pin = "" }
                is PinManager.VerifyResult.LockedOut -> error = "حاول بعد ${r.minutes} دقيقة"
            }
        }, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().height(56.dp)) {
            Text(stringResource(R.string.common_continue), style = MaterialTheme.typography.titleMedium)
        }
    }
}
