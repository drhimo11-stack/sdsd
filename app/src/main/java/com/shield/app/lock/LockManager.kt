package com.shield.app.lock

import android.content.Context
import android.util.Log
import android.util.Base64
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.PBEParameterSpec

class LockManager private constructor(context: Context) {
    private val prefs = context.getSharedPreferences("shield_lock", Context.MODE_PRIVATE)
    private val aux = context.getSharedPreferences("shield_lock_aux", Context.MODE_PRIVATE)

    fun activateLock(days: Int) {
        require(days in 1..365) { "days must be 1..365" }
        val now = System.currentTimeMillis()
        val end = now + days.toLong() * 86_400_000L
        prefs.edit()
            .putString(KEY_END, encrypt(end.toString()))
            .putBoolean(KEY_ACTIVE, true)
            .apply()
        aux.edit().putLong(KEY_LAST_SEEN, now).apply()
        Log.i(TAG, "Lock activated — ends at ${Date(end)}")
    }

    fun isLocked(): Boolean = remainingMs() > 0

    fun remainingMs(): Long {
        val enc = prefs.getString(KEY_END, null) ?: return -1
        val plain = decrypt(enc) ?: return -1
        val end = plain.toLongOrNull() ?: return -1
        val now = System.currentTimeMillis()
        val lastSeen = aux.getLong(KEY_LAST_SEEN, now)
        // Anti-rewind: clock jumping backwards > grace period extends the lock
        if (now + REWIND_GRACE_MS < lastSeen) {
            val jump = lastSeen - now
            val newEnd = end + jump
            prefs.edit().putString(KEY_END, encrypt(newEnd.toString())).apply()
            aux.edit().putLong(KEY_LAST_SEEN, now).apply()
            Log.w(TAG, "Clock rewind detected — lock extended by ${jump / 1000}s")
            return newEnd - now
        }
        if (now > lastSeen) aux.edit().putLong(KEY_LAST_SEEN, now).apply()
        return end - now
    }

    fun remainingText(): String {
        val ms = remainingMs()
        if (ms <= 0) return "—"
        val totalSec = ms / 1000
        val d = totalSec / 86_400
        val h = (totalSec % 86_400) / 3_600
        val m = (totalSec % 3_600) / 60
        return buildString {
            if (d > 0) append("${d}d ")
            if (h > 0) append("${h}h ")
            if (m > 0 && d == 0L) append("${m}m")
        }.trim().ifEmpty { "<1m" }
    }

    fun endTimeText(): String {
        val enc = prefs.getString(KEY_END, null) ?: return "—"
        val plain = decrypt(enc) ?: return "—"
        val end = plain.toLongOrNull() ?: return "—"
        return SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(end))
    }

    private fun encrypt(plain: String): String {
        val salt = ensureSalt()
        val key = deriveKey(salt)
        val cipher = Cipher.getInstance("PBEWithMD5AndDES")
        cipher.init(Cipher.ENCRYPT_MODE, key, PBEParameterSpec(salt, ITER))
        return Base64.encodeToString(cipher.doFinal(plain.toByteArray()), Base64.NO_WRAP)
    }

    private fun decrypt(enc: String): String? = try {
        val salt = ensureSalt()
        val key = deriveKey(salt)
        val cipher = Cipher.getInstance("PBEWithMD5AndDES")
        cipher.init(Cipher.DECRYPT_MODE, key, PBEParameterSpec(salt, ITER))
        String(cipher.doFinal(Base64.decode(enc, Base64.NO_WRAP)))
    } catch (e: Exception) { Log.e(TAG, "decrypt failed", e); null }

    private fun ensureSalt(): ByteArray {
        val existing = aux.getString(KEY_SALT, null)
        if (existing != null) return Base64.decode(existing, Base64.NO_WRAP)
        val newSalt = ByteArray(16).also { java.security.SecureRandom().nextBytes(it) }
        aux.edit().putString(KEY_SALT, Base64.encodeToString(newSalt, Base64.NO_WRAP)).apply()
        return newSalt
    }

    private fun deriveKey(salt: ByteArray): SecretKey {
        val spec = PBEKeySpec(PASSPHRASE.toCharArray(), salt, ITER)
        return SecretKeyFactory.getInstance("PBEWithMD5AndDES").generateSecret(spec)
    }

    companion object {
        private const val TAG = "LockManager"
        private const val KEY_END = "lock_end_enc"
        private const val KEY_ACTIVE = "lock_active"
        private const val KEY_SALT = "lock_salt"
        private const val KEY_LAST_SEEN = "lock_last_seen"
        private const val PASSPHRASE = "Shield-2-key-2025-mit"
        private const val ITER = 2048
        private const val REWIND_GRACE_MS = 60_000L

        @Volatile private var instance: LockManager? = null
        fun get(c: Context): LockManager = instance ?: synchronized(this) {
            instance ?: LockManager(c.applicationContext).also { instance = it }
        }
    }
}
