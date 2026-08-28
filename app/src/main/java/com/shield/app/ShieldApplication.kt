package com.shield.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import com.shield.app.stats.StatsRepository

class ShieldApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        instance = this
        statsRepository = StatsRepository(this)
        registerNotificationChannels()
    }

    private fun registerNotificationChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_PROTECTION, getString(R.string.channel_protection),
                NotificationManager.IMPORTANCE_LOW).apply {
                description = getString(R.string.channel_protection_desc)
                setShowBadge(false)
            }
        )
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_BLOCKED, getString(R.string.channel_blocked),
                NotificationManager.IMPORTANCE_HIGH).apply {
                description = getString(R.string.channel_blocked_desc)
                enableVibration(true)
            }
        )
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_TAMPER, getString(R.string.channel_tamper),
                NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Shown when someone tries to disable protection"
            }
        )
    }

    companion object {
        const val CHANNEL_PROTECTION = "shield_protection"
        const val CHANNEL_BLOCKED = "shield_blocked"
        const val CHANNEL_TAMPER = "shield_tamper"

        lateinit var instance: ShieldApplication; private set
        lateinit var statsRepository: StatsRepository; private set
    }
}
