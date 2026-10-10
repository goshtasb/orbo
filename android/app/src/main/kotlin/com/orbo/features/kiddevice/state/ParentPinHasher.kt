package com.orbo.features.kiddevice.state

import com.orbo.shared.profile.ParentPin
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.inject.Inject
import javax.inject.Singleton

/** PRD v2 S1.4: 4–6 digits, stored only as PBKDF2-SHA256(salt, pin). Verify is constant-time. */
@Singleton
class ParentPinHasher @Inject constructor() {
    fun isValidFormat(pin: String): Boolean = pin.length in 4..6 && pin.all { it in '0'..'9' }

    fun hash(pin: String, iterations: Int = ITERATIONS): ParentPin {
        require(isValidFormat(pin)) { "PIN must be 4–6 digits" }
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        return ParentPin(derive(pin, salt, iterations).toHex(), salt.toHex(), iterations)
    }

    fun verify(pin: String, stored: ParentPin): Boolean {
        if (!isValidFormat(pin)) return false
        val actual = derive(pin, stored.saltHex.fromHex(), stored.iterations)
        return MessageDigest.isEqual(actual, stored.hashHex.fromHex())
    }

    private fun derive(pin: String, salt: ByteArray, iterations: Int): ByteArray {
        val spec = PBEKeySpec(pin.toCharArray(), salt, iterations, 256)
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
    }

    private fun ByteArray.toHex() = joinToString("") { "%02x".format(it) }
    private fun String.fromHex() = chunked(2).map { it.toInt(16).toByte() }.toByteArray()

    companion object { const val ITERATIONS = 60_000 }
}
