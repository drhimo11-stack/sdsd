package com.shield.app.stats

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface BlockedAttemptDao {
    @Insert
    suspend fun insert(attempt: BlockedAttempt): Long

    @Insert
    fun insertBlocking(attempt: BlockedAttempt): Long

    @Query("SELECT COUNT(*) FROM blocked_attempts WHERE timestamp >= :since")
    suspend fun countSince(since: Long): Int

    @Query("SELECT host, COUNT(*) AS cnt FROM blocked_attempts WHERE timestamp >= :since GROUP BY host ORDER BY cnt DESC LIMIT :limit")
    suspend fun topHostsSince(since: Long, limit: Int): List<HostCount>

    data class HostCount(val host: String, val cnt: Int)
}
