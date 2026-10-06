package com.orbo.shared.store

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream
import java.security.GeneralSecurityException

/**
 * DataStore serializer: JSON snapshot → [BlobCipher] → disk (ADR-010). An unreadable file raises
 * [CorruptionException]; the store's corruption handler replaces it with [defaultValue] (fail closed: no
 * consent record, no profiles, until the parent sets them up again). Never logs contents.
 */
class EncryptedJsonSerializer<T>(
    private val serializer: KSerializer<T>,
    private val cipher: BlobCipher,
    override val defaultValue: T,
    private val json: Json = Json { ignoreUnknownKeys = true; encodeDefaults = true },
) : Serializer<T> {
    override suspend fun readFrom(input: InputStream): T {
        val bytes = input.readBytes()
        if (bytes.isEmpty()) return defaultValue
        return try {
            json.decodeFromString(serializer, cipher.decrypt(bytes).decodeToString())
        } catch (e: GeneralSecurityException) {
            throw CorruptionException("store unreadable (${e.javaClass.simpleName})", e)
        } catch (e: SerializationException) {
            throw CorruptionException("store schema mismatch (${e.javaClass.simpleName})", e)
        } catch (e: IllegalArgumentException) {
            throw CorruptionException("store blob invalid", e)
        }
    }

    override suspend fun writeTo(t: T, output: OutputStream) {
        output.write(cipher.encrypt(json.encodeToString(serializer, t).encodeToByteArray()))
    }
}
