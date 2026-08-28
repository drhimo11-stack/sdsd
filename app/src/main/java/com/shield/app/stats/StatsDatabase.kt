package com.shield.app.stats

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [BlockedAttempt::class], version = 1, exportSchema = false)
abstract class StatsDatabase : RoomDatabase() {
    abstract fun blockedAttemptDao(): BlockedAttemptDao
    companion object {
        @Volatile private var instance: StatsDatabase? = null
        fun get(c: Context): StatsDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(c.applicationContext, StatsDatabase::class.java, "shield_stats.db")
                .fallbackToDestructiveMigration().build().also { instance = it }
        }
    }
}
