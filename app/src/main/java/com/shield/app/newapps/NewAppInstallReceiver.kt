package com.shield.app.newapps

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.shield.app.ShieldApplication
import com.shield.app.accessibility.ShieldKeepAliveService
import com.shield.app.blocklist.BlocklistDatabase
import com.shield.app.blocklist.BlocklistItem
import com.shield.app.lock.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Auto-block newly installed apps (when the user enabled this toggle).
 *
 * When Android broadcasts PACKAGE_ADDED for a new package, we:
 *  1. Check if SettingsState.autoBlockNewApps is true
 *  2. If so, add the package name to the user blocklist
 *
 * This means the new app will be blocked the moment the user tries to
 * open it — which is the same behaviour as BlockerHero.
 */
class NewAppInstallReceiver : BroadcastReceiver() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_PACKAGE_ADDED) return
        val pkg = intent.data?.schemeSpecificPart ?: return
        // Ignore our own package updates
        if (pkg == context.packageName) return

        scope.launch {
            val settings = SettingsRepository.get(context).get()
            if (!settings.autoBlockNewApps) return@launch

            // Don't auto-block system dialer / phone apps
            val systemApps = setOf(
                "com.android.dialer", "com.android.phone", "com.google.android.dialer",
                "com.android.settings", "com.android.systemui",
                "com.google.android.googlequicksearchbox",
                "com.android.contacts", "com.google.android.contacts"
            )
            if (pkg in systemApps) return@launch

            BlocklistDatabase.get(context).blocklistDao()
                .insert(BlocklistItem(pattern = pkg))
            ShieldApplication.statsRepository.recordBlock(pkg, "new_app_auto_blocked")
        }
    }
}
