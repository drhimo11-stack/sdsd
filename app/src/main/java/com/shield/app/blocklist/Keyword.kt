package com.shield.app.blocklist

import android.util.Log

/**
 * Wraps a regex pattern that matches against any visible text on screen.
 *
 * Patterns are CASE-INSENSITIVE (we compile with RegexOption.IGNORE_CASE).
 * Pattern "porn" matches "pornhub", "pornography", "free porn", etc.
 */
data class Keyword(val pattern: String, val regex: Regex) {
    companion object {
        fun from(pattern: String): Keyword? = try {
            Keyword(
                pattern = pattern,
                regex = Regex(pattern, RegexOption.IGNORE_CASE)
            )
        } catch (e: Exception) {
            Log.w("Keyword", "Invalid regex: $pattern — ${e.message}")
            null
        }
    }

    fun matches(text: String): Boolean = regex.containsMatchIn(text)
    fun findFirst(text: String): String? = regex.find(text)?.value
}
