package com.shield.app.stats

import android.content.Context
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class StatsRepository(context: Context) {
    private val dao = StatsDatabase.get(context).blockedAttemptDao()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _todayCount = MutableStateFlow(0)
    val todayCount: StateFlow<Int> = _todayCount.asStateFlow()

    fun recordBlock(host: String, reason: String) {
        scope.launch {
            try {
                dao.insert(BlockedAttempt(host = host.lowercase(), reason = reason))
                refreshTodayCount()
            } catch (e: Exception) { Log.e(TAG, "Failed to record", e) }
        }
    }

    private suspend fun refreshTodayCount() {
        _todayCount.value = dao.countSince(startOfToday())
    }

    suspend fun countSince(millis: Long): Int = withContext(Dispatchers.IO) { dao.countSince(millis) }
    suspend fun topHostsSince(millis: Long, limit: Int = 10): List<BlockedAttemptDao.HostCount> =
        withContext(Dispatchers.IO) { dao.topHostsSince(millis, limit) }

    private fun startOfToday(): Long {
        val c = java.util.Calendar.getInstance()
        c.set(java.util.Calendar.HOUR_OF_DAY, 0)
        c.set(java.util.Calendar.MINUTE, 0)
        c.set(java.util.Calendar.SECOND, 0)
        c.set(java.util.Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    fun startOfWeek(): Long = System.currentTimeMillis() - 7L * 86_400_000L

    companion object { private const val TAG = "StatsRepo" }
}
