package com.shield.app.pin

import android.content.Context
import android.util.Base64
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class PinManager private constructor(context: Context) {
    private val prefs = context.getSharedPreferences("shield_pin", Context.MODE_PRIVATE)
    private val aux = context.getSharedPreferences("shield_pin_aux", Context.MODE_PRIVATE)

    fun isSet(): Boolean = prefs.getString(KEY_HASH, null) != null

    fun setPin(pin: String) {
        require(pin.length in 4..8 && pin.all { it.isDigit() }) { "PIN must be 4-8 digits" }
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val hash = pbkdf2(pin, salt)
        prefs.edit()
            .putString(KEY_SALT, b64(salt))
            .putString(KEY_HASH, b64(hash))
            .apply()
        aux.edit().clear().apply()
    }

    fun verify(pin: String): VerifyResult {
        if (isLockedOut()) return VerifyResult.LockedOut(lockedOutMinutes())
        val stored = prefs.getString(KEY_HASH, null) ?: return VerifyResult.NotSet
        val saltB64 = prefs.getString(KEY_SALT, null) ?: return VerifyResult.NotSet
        val salt = b64d(saltB64)
        val computed = pbkdf2(pin, salt)
        val ok = constantTimeEquals(computed, b64d(stored))
        return if (ok) {
            aux.edit().clear().apply()
            VerifyResult.Ok
        } else {
            val attempts = aux.getInt(KEY_ATTEMPTS, 0) + 1
            val backoffMin = computeBackoffMinutes(attempts)
            aux.edit()
                .putInt(KEY_ATTEMPTS, attempts)
                .putLong(KEY_LOCKED_UNTIL, System.currentTimeMillis() + backoffMin * 60_000L)
                .apply()
            VerifyResult.Wrong(remainingAttempts(attempts))
        }
    }

    private fun remainingAttempts(count: Int): Int = (MAX - count).coerceAtLeast(0)
    private fun isLockedOut(): Boolean = System.currentTimeMillis() < aux.getLong(KEY_LOCKED_UNTIL, 0)
    private fun lockedOutMinutes(): Long {
        val ms = aux.getLong(KEY_LOCKED_UNTIL, 0) - System.currentTimeMillis()
        return (ms / 60_000L).coerceAtLeast(1)
    }
    private fun computeBackoffMinutes(count: Int): Long {
        if (count <= MAX) return 1
        val extra = count - MAX
        return (1L shl (extra - 1).coerceAtMost(6)).coerceAtMost(60L)
    }
    private fun pbkdf2(pin: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(pin.toCharArray(), salt, ITER, 256)
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
    }
    private fun b64(b: ByteArray): String = Base64.encodeToString(b, Base64.NO_WRAP)
    private fun b64d(s: String): ByteArray = Base64.decode(s, Base64.NO_WRAP)
    private fun constantTimeEquals(a: ByteArray, b: ByteArray): Boolean {
        if (a.size != b.size) return false
        var d = 0
        for (i in a.indices) d = d or (a[i].toInt() xor b[i].toInt())
        return d == 0
    }

    sealed class VerifyResult {
        object Ok : VerifyResult()
        object NotSet : VerifyResult()
        data class Wrong(val remaining: Int) : VerifyResult()
        data class LockedOut(val minutes: Long) : VerifyResult()
    }

    companion object {
        private const val KEY_SALT = "pin_salt"
        private const val KEY_HASH = "pin_hash"
        private const val KEY_ATTEMPTS = "pin_attempts"
        private const val KEY_LOCKED_UNTIL = "pin_locked_until"
        private const val ITER = 100_000
        private const val MAX = 5

        @Volatile private var instance: PinManager? = null
        fun get(c: Context): PinManager = instance ?: synchronized(this) {
            instance ?: PinManager(c.applicationContext).also { instance = it }
        }
    }
}
