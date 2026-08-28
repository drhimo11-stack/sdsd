package com.shield.app.blocklist

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BlocklistDao {
    @Query("SELECT * FROM blocklist_items ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<BlocklistItem>>

    @Query("SELECT pattern FROM blocklist_items")
    suspend fun getAllPatterns(): List<String>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(item: BlocklistItem): Long

    @Query("DELETE FROM blocklist_items WHERE pattern = :pattern")
    suspend fun deleteByPattern(pattern: String)

    @Delete
    suspend fun delete(item: BlocklistItem)
}

@Dao
interface WhitelistDao {
    @Query("SELECT * FROM whitelist_items ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<WhitelistItem>>

    @Query("SELECT pattern FROM whitelist_items")
    suspend fun getAllPatterns(): List<String>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(item: WhitelistItem): Long

    @Query("DELETE FROM whitelist_items WHERE pattern = :pattern")
    suspend fun deleteByPattern(pattern: String)

    @Delete
    suspend fun delete(item: WhitelistItem)
}
