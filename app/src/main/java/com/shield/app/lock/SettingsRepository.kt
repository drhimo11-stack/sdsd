package com.shield.app.lock

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

private val Context.settingsDataStore by preferencesDataStore("shield_settings")

class SettingsRepository private constructor(private val context: Context) {

    data class SettingsState(
        val blockYtShorts: Boolean = true,
        val blockIgReels: Boolean = true,
        val blockIgSearch: Boolean = true,
        val blockTelegramSearch: Boolean = true,
        val blockSnapchatStories: Boolean = true,
        val blockWhatsappChannels: Boolean = true,
        val blockImageSearch: Boolean = true,
        val blockUnsupportedBrowsers: Boolean = true,
        val autoBlockNewApps: Boolean = false,
        val blockAdminSettings: Boolean = true,
        val showBlockedNotifications: Boolean = true,
        val showDailyQuote: Boolean = true,
        val fingerprintEnabled: Boolean = false,
        val customMessage: String = "أنت محمي — ابتعد عن هذا الطريق",
        val countdownSeconds: Int = 3,
        val redirectUrl: String = "",
        val focusEnabled: Boolean = false,
        val focusStartMinutes: Int = 22 * 60,    // 22:00
        val focusEndMinutes: Int = 6 * 60,         // 06:00
        val focusAllowedPackages: String = "com.android.dialer,com.android.phone,com.google.android.dialer"
    )

    private object Keys {
        val YT_SHORTS = booleanPreferencesKey("block_yt_shorts")
        val IG_REELS = booleanPreferencesKey("block_ig_reels")
        val IG_SEARCH = booleanPreferencesKey("block_ig_search")
        val TELEGRAM = booleanPreferencesKey("block_telegram")
        val SNAPCHAT = booleanPreferencesKey("block_snapchat")
        val WHATSAPP = booleanPreferencesKey("block_whatsapp")
        val IMG_SEARCH = booleanPreferencesKey("block_img_search")
        val UNSUPPORTED_BROWSER = booleanPreferencesKey("block_unsupported_browser")
        val AUTO_NEW = booleanPreferencesKey("auto_block_new")
        val BLOCK_ADMIN = booleanPreferencesKey("block_admin")
        val BLOCKED_NOTIF = booleanPreferencesKey("blocked_notif")
        val DAILY_QUOTE = booleanPreferencesKey("daily_quote")
        val FINGERPRINT = booleanPreferencesKey("fingerprint")
        val CUSTOM_MSG = stringPreferencesKey("custom_message")
        val COUNTDOWN = intPreferencesKey("countdown")
        val REDIRECT_URL = stringPreferencesKey("redirect_url")
        val FOCUS_ENABLED = booleanPreferencesKey("focus_enabled")
        val FOCUS_START = intPreferencesKey("focus_start")
        val FOCUS_END = intPreferencesKey("focus_end")
        val FOCUS_ALLOWED = stringPreferencesKey("focus_allowed")
    }

    val state: Flow<SettingsState> = context.settingsDataStore.data.map { p ->
        SettingsState(
            blockYtShorts = p[Keys.YT_SHORTS] ?: true,
            blockIgReels = p[Keys.IG_REELS] ?: true,
            blockIgSearch = p[Keys.IG_SEARCH] ?: true,
            blockTelegramSearch = p[Keys.TELEGRAM] ?: true,
            blockSnapchatStories = p[Keys.SNAPCHAT] ?: true,
            blockWhatsappChannels = p[Keys.WHATSAPP] ?: true,
            blockImageSearch = p[Keys.IMG_SEARCH] ?: true,
            blockUnsupportedBrowsers = p[Keys.UNSUPPORTED_BROWSER] ?: true,
            autoBlockNewApps = p[Keys.AUTO_NEW] ?: false,
            blockAdminSettings = p[Keys.BLOCK_ADMIN] ?: true,
            showBlockedNotifications = p[Keys.BLOCKED_NOTIF] ?: true,
            showDailyQuote = p[Keys.DAILY_QUOTE] ?: true,
            fingerprintEnabled = p[Keys.FINGERPRINT] ?: false,
            customMessage = p[Keys.CUSTOM_MSG] ?: "أنت محمي — ابتعد عن هذا الطريق",
            countdownSeconds = p[Keys.COUNTDOWN] ?: 3,
            redirectUrl = p[Keys.REDIRECT_URL] ?: "",
            focusEnabled = p[Keys.FOCUS_ENABLED] ?: false,
            focusStartMinutes = p[Keys.FOCUS_START] ?: (22 * 60),
            focusEndMinutes = p[Keys.FOCUS_END] ?: (6 * 60),
            focusAllowedPackages = p[Keys.FOCUS_ALLOWED] ?: "com.android.dialer,com.android.phone,com.google.android.dialer"
        )
    }

    suspend fun setBlockYtShorts(v: Boolean) = context.settingsDataStore.edit { it[Keys.YT_SHORTS] = v }
    suspend fun setBlockIgReels(v: Boolean) = context.settingsDataStore.edit { it[Keys.IG_REELS] = v }
    suspend fun setBlockIgSearch(v: Boolean) = context.settingsDataStore.edit { it[Keys.IG_SEARCH] = v }
    suspend fun setBlockTelegram(v: Boolean) = context.settingsDataStore.edit { it[Keys.TELEGRAM] = v }
    suspend fun setBlockSnapchat(v: Boolean) = context.settingsDataStore.edit { it[Keys.SNAPCHAT] = v }
    suspend fun setBlockWhatsapp(v: Boolean) = context.settingsDataStore.edit { it[Keys.WHATSAPP] = v }
    suspend fun setBlockImageSearch(v: Boolean) = context.settingsDataStore.edit { it[Keys.IMG_SEARCH] = v }
    suspend fun setBlockUnsupportedBrowsers(v: Boolean) = context.settingsDataStore.edit { it[Keys.UNSUPPORTED_BROWSER] = v }
    suspend fun setAutoBlockNewApps(v: Boolean) = context.settingsDataStore.edit { it[Keys.AUTO_NEW] = v }
    suspend fun setBlockAdmin(v: Boolean) = context.settingsDataStore.edit { it[Keys.BLOCK_ADMIN] = v }
    suspend fun setShowBlockedNotif(v: Boolean) = context.settingsDataStore.edit { it[Keys.BLOCKED_NOTIF] = v }
    suspend fun setShowDailyQuote(v: Boolean) = context.settingsDataStore.edit { it[Keys.DAILY_QUOTE] = v }
    suspend fun setFingerprint(v: Boolean) = context.settingsDataStore.edit { it[Keys.FINGERPRINT] = v }
    suspend fun setCustomMessage(v: String) = context.settingsDataStore.edit { it[Keys.CUSTOM_MSG] = v }
    suspend fun setCountdown(v: Int) = context.settingsDataStore.edit { it[Keys.COUNTDOWN] = v }
    suspend fun setRedirectUrl(v: String) = context.settingsDataStore.edit { it[Keys.REDIRECT_URL] = v }
    suspend fun setFocusEnabled(v: Boolean) = context.settingsDataStore.edit { it[Keys.FOCUS_ENABLED] = v }
    suspend fun setFocusStart(v: Int) = context.settingsDataStore.edit { it[Keys.FOCUS_START] = v }
    suspend fun setFocusEnd(v: Int) = context.settingsDataStore.edit { it[Keys.FOCUS_END] = v }
    suspend fun setFocusAllowed(v: String) = context.settingsDataStore.edit { it[Keys.FOCUS_ALLOWED] = v }

    fun get(): SettingsState = runBlocking { state.first() }

    companion object {
        @Volatile private var instance: SettingsRepository? = null
        fun get(c: Context): SettingsRepository = instance ?: synchronized(this) {
            instance ?: SettingsRepository(c.applicationContext).also { instance = it }
        }
    }
}
