package com.shield.app.ui

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shield.app.accessibility.ShieldAccessibilityService
import com.shield.app.accessibility.ShieldKeepAliveService
import com.shield.app.admin.ShieldDeviceAdminReceiver
import com.shield.app.blocklist.BlocklistDatabase
import com.shield.app.blocklist.BlocklistItem
import com.shield.app.blocklist.BlocklistRepository
import com.shield.app.lock.LockManager
import com.shield.app.lock.SettingsRepository
import com.shield.app.pin.PinManager
import com.shield.app.stats.BlockedAttemptDao
import com.shield.app.stats.ShieldApplication
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    sealed class Screen {
        object Welcome : Screen()
        object PinSetup : Screen()
        object PinVerify : Screen()
        object Home : Screen()
        object LockSetup : Screen()
        object FocusMode : Screen()
        object Blocklist : Screen()
        object Whitelist : Screen()
        object Stats : Screen()
        object Settings : Screen()
    }

    private val _screen = MutableStateFlow<Screen>(Screen.Home)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    data class UiState(
        val isAccessibilityEnabled: Boolean = false,
        val isAdminEnabled: Boolean = false,
        val isPinSet: Boolean = false,
        val isLocked: Boolean = false,
        val remainingText: String = "—",
        val endTimeText: String = "—",
        val blockedToday: Int = 0,
        val blockedWeek: Int = 0,
        val blockedTotal: Int = 0,
        val topHosts: List<BlockedAttemptDao.HostCount> = emptyList(),
        val settings: SettingsRepository.SettingsState = SettingsRepository.SettingsState()
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private lateinit var appContext: Context

    fun init(context: Context) {
        appContext = context.applicationContext
        // Persist "was active" so BootReceiver can restart us after reboot
        appContext.getSharedPreferences("shield_state", Context.MODE_PRIVATE)
            .edit().putBoolean("was_active", true).apply()
        ShieldKeepAliveService.start(appContext)

        // Start a single long-running collector for settings state
        viewModelScope.launch {
            SettingsRepository.get(appContext).state.collect { st ->
                _state.update { it.copy(settings = st) }
            }
        }
        refreshAll()
    }

    fun refreshAll() {
        val lock = LockManager.get(appContext)
        val pin = PinManager.get(appContext)
        val admin = appContext.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val adminCn = ShieldDeviceAdminReceiver.componentName(appContext)
        _state.update {
            it.copy(
                isAccessibilityEnabled = ShieldAccessibilityService.isEnabled(appContext),
                isAdminEnabled = admin.isAdminActive(adminCn),
                isPinSet = pin.isSet(),
                isLocked = lock.isLocked(),
                remainingText = lock.remainingText(),
                endTimeText = lock.endTimeText()
            )
        }
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val today = com.shield.app.ShieldApplication.statsRepository.countSince(startOfToday())
            val week = com.shield.app.ShieldApplication.statsRepository.countSince(now - 7L * 86_400_000L)
            val total = com.shield.app.ShieldApplication.statsRepository.countSince(0)
            val top = com.shield.app.ShieldApplication.statsRepository.topHostsSince(now - 7L * 86_400_000L, 10)
            _state.update { it.copy(blockedToday = today, blockedWeek = week, blockedTotal = total, topHosts = top) }
        }
    }

    // -- Lock --
    fun activateLock(days: Int) {
        LockManager.get(appContext).activateLock(days)
        refreshAll()
    }

    // -- PIN --
    fun setPin(pin: String) {
        PinManager.get(appContext).setPin(pin)
        refreshAll()
    }
    fun verifyPin(pin: String): PinManager.VerifyResult = PinManager.get(appContext).verify(pin)

    // -- Blocklist --
    suspend fun addBlock(pattern: String): Boolean {
        val repo = BlocklistRepository(appContext)
        val ok = repo.addUserBlock(pattern)
        if (ok) refreshAll()
        return ok
    }
    suspend fun removeBlock(pattern: String) {
        val repo = BlocklistRepository(appContext)
        repo.removeUserBlock(pattern)
        refreshAll()
    }
    suspend fun addWhitelist(pattern: String): Boolean {
        val repo = BlocklistRepository(appContext)
        val ok = repo.addWhitelist(pattern)
        if (ok) refreshAll()
        return ok
    }
    suspend fun removeWhitelist(pattern: String) {
        val repo = BlocklistRepository(appContext)
        repo.removeWhitelist(pattern)
        refreshAll()
    }

    // -- Settings toggles --
    fun setBlockYtShorts(v: Boolean) = viewModelScope.launch { SettingsRepository.get(appContext).setBlockYtShorts(v) }
    fun setBlockIgReels(v: Boolean) = viewModelScope.launch { SettingsRepository.get(appContext).setBlockIgReels(v) }
    fun setBlockIgSearch(v: Boolean) = viewModelScope.launch { SettingsRepository.get(appContext).setBlockIgSearch(v) }
    fun setBlockTelegram(v: Boolean) = viewModelScope.launch { SettingsRepository.get(appContext).setBlockTelegram(v) }
    fun setBlockSnapchat(v: Boolean) = viewModelScope.launch { SettingsRepository.get(appContext).setBlockSnapchat(v) }
    fun setBlockWhatsapp(v: Boolean) = viewModelScope.launch { SettingsRepository.get(appContext).setBlockWhatsapp(v) }
    fun setBlockImageSearch(v: Boolean) = viewModelScope.launch { SettingsRepository.get(appContext).setBlockImageSearch(v) }
    fun setBlockUnsupportedBrowsers(v: Boolean) = viewModelScope.launch { SettingsRepository.get(appContext).setBlockUnsupportedBrowsers(v) }
    fun setAutoBlockNewApps(v: Boolean) = viewModelScope.launch { SettingsRepository.get(appContext).setAutoBlockNewApps(v) }
    fun setBlockAdmin(v: Boolean) = viewModelScope.launch { SettingsRepository.get(appContext).setBlockAdmin(v) }
    fun setShowBlockedNotif(v: Boolean) = viewModelScope.launch { SettingsRepository.get(appContext).setShowBlockedNotif(v) }
    fun setShowDailyQuote(v: Boolean) = viewModelScope.launch { SettingsRepository.get(appContext).setShowDailyQuote(v) }
    fun setFingerprint(v: Boolean) = viewModelScope.launch { SettingsRepository.get(appContext).setFingerprint(v) }
    fun setCustomMessage(v: String) = viewModelScope.launch { SettingsRepository.get(appContext).setCustomMessage(v) }
    fun setCountdown(v: Int) = viewModelScope.launch { SettingsRepository.get(appContext).setCountdown(v) }
    fun setRedirectUrl(v: String) = viewModelScope.launch { SettingsRepository.get(appContext).setRedirectUrl(v) }
    fun setFocusEnabled(v: Boolean) = viewModelScope.launch { SettingsRepository.get(appContext).setFocusEnabled(v) }
    fun setFocusStart(v: Int) = viewModelScope.launch { SettingsRepository.get(appContext).setFocusStart(v) }
    fun setFocusEnd(v: Int) = viewModelScope.launch { SettingsRepository.get(appContext).setFocusEnd(v) }

    // -- Navigation --
    fun navigate(screen: Screen) { _screen.value = screen }

    fun openAdminSettings(activity: android.app.Activity) {
        val comp = ShieldDeviceAdminReceiver.componentName(appContext)
        val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
            .putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, comp)
        activity.startActivity(intent)
    }

    fun openAccessibilitySettings(activity: android.app.Activity) {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        activity.startActivity(intent)
    }

    private fun startOfToday(): Long {
        val c = java.util.Calendar.getInstance()
        c.set(java.util.Calendar.HOUR_OF_DAY, 0)
        c.set(java.util.Calendar.MINUTE, 0)
        c.set(java.util.Calendar.SECOND, 0)
        c.set(java.util.Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }
}
