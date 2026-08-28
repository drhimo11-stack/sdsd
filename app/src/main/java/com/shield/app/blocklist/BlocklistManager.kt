package com.shield.app.blocklist

import android.content.Context
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.BufferedReader
import java.io.InputStreamReader

/**
 * Loads and merges the global blocklist (built-in res/raw/blocked_keywords.txt)
 * with the user-added blocklist (stored in Room DB).
 *
 * Maintains an in-memory list of compiled [Keyword] objects for fast matching.
 * Whenever the user adds/removes a keyword, the cache is invalidated and
 * reloaded via [BlocklistManager.reload].
 *
 * The whitelist (also user-defined) is checked FIRST — if any whitelist
 * keyword matches the text, we skip the blocklist check entirely.
 */
class BlocklistManager private constructor(private val context: Context) {

    private var blocklistPatterns: List<Keyword> = emptyList()
    private var whitelistPatterns: List<Keyword> = emptyList()
    private var globalPatternsCount: Int = 0

    private val _state = MutableStateFlow(0)
    val state: StateFlow<Int> = _state.asStateFlow()

    fun reload(globalKeywords: List<String>, userBlocklist: List<String>, whitelist: List<String>) {
        val global = loadFromRaw()
        val user = userBlocklist.mapNotNull { Keyword.from(it.trim()) }
        val white = whitelist.mapNotNull { Keyword.from(it.trim()) }

        blocklistPatterns = global + user
        whitelistPatterns = white
        globalPatternsCount = global.size

        Log.i(TAG, "Loaded ${blocklistPatterns.size} block patterns (${global.size} built-in, ${user.size} user), ${white.size} whitelist patterns")
        _state.value = _state.value + 1
    }

    /** Returns the matched keyword if [text] should be blocked, null otherwise. */
    fun checkBlock(text: String): String? {
        if (text.isBlank()) return null
        // Whitelist first
        for (w in whitelistPatterns) {
            if (w.matches(text)) return null
        }
        for (b in blocklistPatterns) {
            val m = b.findFirst(text)
            if (m != null) return m
        }
        return null
    }

    val totalBlockPatterns: Int get() = blocklistPatterns.size
    val totalWhitelistPatterns: Int get() = whitelistPatterns.size
    val builtInPatterns: Int get() = globalPatternsCount

    private fun loadFromRaw(): List<Keyword> {
        val res = context.resources
        val id = res.getIdentifier("blocked_keywords", "raw", context.packageName)
        if (id == 0) return emptyList()
        return BufferedReader(InputStreamReader(res.openRawResource(id))).useLines { seq ->
            seq.mapNotNull { line ->
                val trimmed = line.trim()
                if (trimmed.isEmpty() || trimmed.startsWith("#")) null
                else Keyword.from(trimmed)
            }.toList()
        }
    }

    companion object {
        private const val TAG = "BlocklistManager"

        @Volatile private var instance: BlocklistManager? = null
        fun get(context: Context): BlocklistManager = instance ?: synchronized(this) {
            instance ?: BlocklistManager(context.applicationContext).also { instance = it }
        }
    }
}
