package com.shield.app.blocklist

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class BlocklistRepository(context: Context) {
    private val blocklistDao = BlocklistDatabase.get(context).blocklistDao()
    private val whitelistDao = BlocklistDatabase.get(context).whitelistDao()
    private val manager = BlocklistManager.get(context)

    val blocklist: Flow<List<BlocklistItem>> = blocklistDao.observeAll()
    val whitelist: Flow<List<WhitelistItem>> = whitelistDao.observeAll()

    suspend fun addUserBlock(pattern: String): Boolean {
        if (pattern.isBlank()) return false
        val ok = Keyword.from(pattern.trim()) ?: return false
        blocklistDao.insert(BlocklistItem(pattern = pattern.trim()))
        refreshCache()
        return true
    }

    suspend fun removeUserBlock(pattern: String) {
        blocklistDao.deleteByPattern(pattern)
        refreshCache()
    }

    suspend fun addWhitelist(pattern: String): Boolean {
        if (pattern.isBlank()) return false
        val ok = Keyword.from(pattern.trim()) ?: return false
        whitelistDao.insert(WhitelistItem(pattern = pattern.trim()))
        refreshCache()
        return true
    }

    suspend fun removeWhitelist(pattern: String) {
        whitelistDao.deleteByPattern(pattern)
        refreshCache()
    }

    /** Refresh the in-memory cache by merging all sources. */
    suspend fun refreshCache() {
        val userPatterns = blocklistDao.getAllPatterns()
        val whitePatterns = whitelistDao.getAllPatterns()
        manager.reload(emptyList(), userPatterns, whitePatterns)
    }

    /** Initial load — also merges the built-in res/raw blocklist. */
    suspend fun initialLoad() {
        val userPatterns = blocklistDao.getAllPatterns()
        val whitePatterns = whitelistDao.getAllPatterns()
        // The manager already loads res/raw internally; we pass empty list to
        // signal "use built-in + add these user ones".
        manager.reload(emptyList(), userPatterns, whitePatterns)
    }

    /** Check a piece of visible text against the merged blocklist. */
    fun checkBlock(text: String): String? = manager.checkBlock(text)
}
