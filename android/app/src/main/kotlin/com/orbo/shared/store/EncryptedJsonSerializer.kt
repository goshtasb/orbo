package com.orbo.shared.store

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.InputStream
import java.io.OutputStream
import java.security.GeneralSecurityException

/** Rewrites a snapshot's JSON from `fromVersion` to `fromVersion + 1`. Pure; tested per version (ADR-010). */
class SnapshotMigration(val fromVersion: Int, val migrate: (JsonObject) -> JsonObject)

/**
 * DataStore serializer: JSON snapshot → [BlobCipher] → disk (ADR-010). Reads apply [migrations] in order from the
 * stored `schemaVersion` up to [currentVersion] before decoding. An unreadable, undecodable or unmigratable file
 * raises [CorruptionException]; the store's corruption handler replaces it with [defaultValue] (fail closed: no
 * consent record, no profiles, until the parent sets them up again). Never logs contents.
 */
class EncryptedJsonSerializer<T>(
    private val serializer: KSerializer<T>,
    private val cipher: BlobCipher,
    override val defaultValue: T,
    private val currentVersion: Int = 1,
    private val migrations: List<SnapshotMigration> = emptyList(),
    private val json: Json = Json { ignoreUnknownKeys = true; encodeDefaults = true },
) : Serializer<T> {
    override suspend fun readFrom(input: InputStream): T {
        val bytes = input.readBytes()
        if (bytes.isEmpty()) return defaultValue
        return try {
            val text = cipher.decrypt(bytes).decodeToString()
            json.decodeFromJsonElement(serializer, migrate(json.parseToJsonElement(text).jsonObject))
        } catch (e: GeneralSecurityException) {
            throw CorruptionException("store unreadable (${e.javaClass.simpleName})", e) // Keystore key lost or blob tampered
        } catch (e: SerializationException) {
            throw CorruptionException("store schema mismatch (${e.javaClass.simpleName})", e)
        } catch (e: IllegalArgumentException) {
            throw CorruptionException("store blob invalid", e)
        } catch (e: IllegalStateException) {
            throw CorruptionException("store migration failed", e)
        }
    }

    override suspend fun writeTo(t: T, output: OutputStream) {
        output.write(cipher.encrypt(json.encodeToString(serializer, t).encodeToByteArray()))
    }

    private fun migrate(obj: JsonObject): JsonObject {
        var current = obj
        var version = current["schemaVersion"]?.jsonPrimitive?.int ?: 1
        while (version < currentVersion) {
            val step = migrations.firstOrNull { it.fromVersion == version } ?: error("no migration from $version")
            current = JsonObject(step.migrate(current) + ("schemaVersion" to JsonPrimitive(version + 1)))
            version += 1
        }
        return current
    }
}
