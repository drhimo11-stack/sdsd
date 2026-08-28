package com.shield.app.accessibility

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED &&
            intent.action != Intent.ACTION_LOCKED_BOOT_COMPLETED) return
        // Restart the keep-alive service so the accessibility service
        // has the right process priority and stays alive.
        val prefs = context.getSharedPreferences("shield_state", Context.MODE_PRIVATE)
        if (prefs.getBoolean("was_active", false)) {
            ShieldKeepAliveService.start(context)
        }
    }
}
