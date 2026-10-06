package com.orbo.shared.store

import androidx.datastore.core.CorruptionException
import com.orbo.shared.profile.AgeBand
import com.orbo.shared.profile.KidProfile
import com.orbo.shared.profile.SettingsSnapshot
import kotlinx.coroutines.test.runTest
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

/** XOR "cipher" so the serializer's framing and failure paths are tested without a Keystore. */
private class XorCipher(private val key: Byte = 0x5A) : BlobCipher {
    override fun encrypt(plain: ByteArray) = byteArrayOf(1) + plain.map { (it.toInt() xor key.toInt()).toByte() }.toByteArray()
    override fun decrypt(blob: ByteArray): ByteArray {
        require(blob.isNotEmpty() && blob[0] == 1.toByte()) { "bad header" }
        return blob.drop(1).map { (it.toInt() xor key.toInt()).toByte() }.toByteArray()
    }
}

class EncryptedJsonSerializerTest {
    private val serializer = EncryptedJsonSerializer(SettingsSnapshot.serializer(), XorCipher(), SettingsSnapshot())
    private val snapshot = SettingsSnapshot(profiles = listOf(KidProfile("p1", "Sam", AgeBand.little, setOf("com.kids.drawing"))))

    @Test
    fun roundTripsAndNeverWritesPlaintext() = runTest {
        val out = ByteArrayOutputStream()
        serializer.writeTo(snapshot, out)
        val bytes = out.toByteArray()
        assertFalse(bytes.decodeToString().contains("Sam"), "nickname visible on disk")
        assertFalse(bytes.decodeToString().contains("com.kids.drawing"))
        assertEquals(snapshot, serializer.readFrom(ByteArrayInputStream(bytes)))
    }

    @Test
    fun emptyFileIsTheDefault() = runTest {
        assertEquals(SettingsSnapshot(), serializer.readFrom(ByteArrayInputStream(ByteArray(0))))
    }

    @Test
    fun unreadableBlobIsCorruptionNotData() = runTest {
        assertFailsWith<CorruptionException> { serializer.readFrom(ByteArrayInputStream(byteArrayOf(9, 9, 9))) }
    }
}
