package com.shield.app.admin

import android.app.admin.DeviceAdminReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast
import com.shield.app.R

class ShieldDeviceAdminReceiver : DeviceAdminReceiver() {
    override fun onEnabled(context: Context, intent: Intent) {
        super.onEnabled(context, intent)
        Toast.makeText(context, R.string.settings_admin_enabled, Toast.LENGTH_SHORT).show()
        Log.i(TAG, "Device admin enabled")
    }

    override fun onDisableRequested(context: Context, intent: Intent): CharSequence {
        Log.w(TAG, "User requested to disable admin")
        return context.getString(R.string.error_cannot_disable_admin_while_locked)
    }

    override fun onDisabled(context: Context, intent: Intent) {
        super.onDisabled(context, intent)
        Toast.makeText(context, R.string.settings_admin_disabled, Toast.LENGTH_SHORT).show()
    }

    companion object {
        private const val TAG = "ShieldAdmin"
        fun componentName(c: Context): ComponentName = ComponentName(c, ShieldDeviceAdminReceiver::class.java)
    }
}
