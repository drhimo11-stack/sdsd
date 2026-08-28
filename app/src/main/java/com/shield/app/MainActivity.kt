package com.shield.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.shield.app.ui.MainViewModel
import com.shield.app.ui.screens.BlocklistScreen
import com.shield.app.ui.screens.FocusModeScreen
import com.shield.app.ui.screens.HomeScreen
import com.shield.app.ui.screens.LockSetupScreen
import com.shield.app.ui.screens.PinSetupScreen
import com.shield.app.ui.screens.PinVerifyScreen
import com.shield.app.ui.screens.SettingsScreen
import com.shield.app.ui.screens.StatsScreen
import com.shield.app.ui.screens.WelcomeScreen
import com.shield.app.ui.screens.WhitelistScreen
import com.shield.app.ui.theme.ShieldTheme

class MainActivity : ComponentActivity() {
    private val vm: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        vm.init(this)
        setContent {
            ShieldTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    AppRouter(vm)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        vm.refreshAll()
    }
}

@Composable
private fun AppRouter(vm: MainViewModel) {
    val screen by vm.screen
    val state by vm.state

    LaunchedEffect(Unit) {
        if (!state.isPinSet && screen == MainViewModel.Screen.Home) {
            vm.navigate(MainViewModel.Screen.Welcome)
        }
    }

    when (screen) {
        MainViewModel.Screen.Welcome -> WelcomeScreen(onStart = { vm.navigate(MainViewModel.Screen.PinSetup) })
        MainViewModel.Screen.PinSetup -> PinSetupScreen(onPinSet = { pin ->
            vm.setPin(pin); vm.navigate(MainViewModel.Screen.Home)
        })
        MainViewModel.Screen.PinVerify -> PinVerifyScreen(
            onVerify = { pin -> vm.verifyPin(pin) },
            onSuccess = { vm.navigate(MainViewModel.Screen.Settings) }
        )
        MainViewModel.Screen.Home -> HomeScreen(
            state = state,
            onActivate = { vm.refreshAll() },
            onOpenLock = { vm.navigate(MainViewModel.Screen.LockSetup) },
            onOpenFocus = { vm.navigate(MainViewModel.Screen.FocusMode) },
            onOpenBlocklist = { vm.navigate(MainViewModel.Screen.Blocklist) },
            onOpenWhitelist = { vm.navigate(MainViewModel.Screen.Whitelist) },
            onOpenStats = { vm.navigate(MainViewModel.Screen.Stats) },
            onOpenSettings = {
                if (state.isPinSet) vm.navigate(MainViewModel.Screen.PinVerify)
                else vm.navigate(MainViewModel.Screen.Settings)
            },
            onOpenAdmin = { /* delegate to SettingsScreen */ vm.navigate(MainViewModel.Screen.Settings) },
            onOpenAccessibility = { vm.navigate(MainViewModel.Screen.Settings) }
        )
        MainViewModel.Screen.LockSetup -> LockSetupScreen(state = state,
            onActivate = { vm.activateLock(it) }, onBack = { vm.navigate(MainViewModel.Screen.Home) })
        MainViewModel.Screen.FocusMode -> FocusModeScreen(state = state,
            onToggle = { vm.setFocusEnabled(it) },
            onStartChange = { vm.setFocusStart(it) },
            onEndChange = { vm.setFocusEnd(it) },
            onBack = { vm.navigate(MainViewModel.Screen.Home) })
        MainViewModel.Screen.Blocklist -> BlocklistScreen(
            onAdd = { vm.addBlock(it) },
            onRemove = { vm.removeBlock(it) },
            onBack = { vm.navigate(MainViewModel.Screen.Home) }
        )
        MainViewModel.Screen.Whitelist -> WhitelistScreen(
            onAdd = { vm.addWhitelist(it) },
            onRemove = { vm.removeWhitelist(it) },
            onBack = { vm.navigate(MainViewModel.Screen.Home) }
        )
        MainViewModel.Screen.Stats -> StatsScreen(state = state, onBack = { vm.navigate(MainViewModel.Screen.Home) })
        MainViewModel.Screen.Settings -> SettingsScreen(
            state = state,
            onBack = { vm.navigate(MainViewModel.Screen.Home) },
            onOpenAdminSettings = { vm.openAdminSettings(this) },
            onOpenAccessibilitySettings = { vm.openAccessibilitySettings(this) },
            onToggleYtShorts = vm::setBlockYtShorts,
            onToggleIgReels = vm::setBlockIgReels,
            onToggleIgSearch = vm::setBlockIgSearch,
            onToggleTelegram = vm::setBlockTelegram,
            onToggleSnapchat = vm::setBlockSnapchat,
            onToggleWhatsapp = vm::setBlockWhatsapp,
            onToggleImageSearch = vm::setBlockImageSearch,
            onToggleUnsupportedBrowsers = vm::setBlockUnsupportedBrowsers,
            onToggleAutoNewApps = vm::setAutoBlockNewApps,
            onToggleBlockedNotif = vm::setShowBlockedNotif,
            onToggleDailyQuote = vm::setShowDailyQuote,
            onToggleFingerprint = vm::setFingerprint,
            onCustomMessageChange = vm::setCustomMessage,
            onCountdownChange = vm::setCountdown,
            onRedirectUrlChange = vm::setRedirectUrl
        )
    }
}
