package com.shield.app.blocklist

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [BlocklistItem::class, WhitelistItem::class],
    version = 1,
    exportSchema = false
)
abstract class BlocklistDatabase : RoomDatabase() {
    abstract fun blocklistDao(): BlocklistDao
    abstract fun whitelistDao(): WhitelistDao

    companion object {
        @Volatile private var instance: BlocklistDatabase? = null
        fun get(context: Context): BlocklistDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                BlocklistDatabase::class.java,
                "shield_blocklist.db"
            ).fallbackToDestructiveMigration().build().also { instance = it }
        }
    }
}
