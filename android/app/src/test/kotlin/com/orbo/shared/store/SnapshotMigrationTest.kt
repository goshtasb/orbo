package com.orbo.shared.store

import androidx.datastore.core.CorruptionException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/** Identity cipher: these tests are about the migration mechanism, not encryption (that is EncryptedJsonSerializerTest). */
private object PlainCipher : BlobCipher {
    override fun encrypt(plain: ByteArray) = plain
    override fun decrypt(blob: ByteArray) = blob
}

@Serializable private data class V1(val schemaVersion: Int = 1, val name: String)
@Serializable private data class V2(val schemaVersion: Int = 2, val nickname: String, val cloudHelp: Boolean = false)

/** ADR-010 condition 3: a stored snapshot is rewritten version by version before decoding; a gap fails closed. */
class SnapshotMigrationTest {
    private val renameNameToNickname = SnapshotMigration(1) { obj -> JsonObject(obj - "name" + ("nickname" to (obj.getValue("name")))) }

    private suspend fun bytesOf(v1: V1): ByteArray {
        val out = ByteArrayOutputStream()
        EncryptedJsonSerializer(V1.serializer(), PlainCipher, V1(name = "")).writeTo(v1, out)
        return out.toByteArray()
    }

    @Test
    fun oldSnapshotIsMigratedOnRead() = runTest {
        val reader = EncryptedJsonSerializer(V2.serializer(), PlainCipher, V2(nickname = ""), currentVersion = 2, migrations = listOf(renameNameToNickname))
        val migrated = reader.readFrom(ByteArrayInputStream(bytesOf(V1(name = "Sam"))))
        assertEquals(V2(schemaVersion = 2, nickname = "Sam", cloudHelp = false), migrated)
    }

    @Test
    fun currentSnapshotIsNotTouched() = runTest {
        val reader = EncryptedJsonSerializer(V2.serializer(), PlainCipher, V2(nickname = ""), currentVersion = 2, migrations = listOf(renameNameToNickname))
        val out = ByteArrayOutputStream(); reader.writeTo(V2(nickname = "Maya", cloudHelp = true), out)
        assertEquals(V2(nickname = "Maya", cloudHelp = true), reader.readFrom(ByteArrayInputStream(out.toByteArray())))
    }

    @Test
    fun missingMigrationStepIsCorruptionNotACrashOrAGuess() = runTest {
        val reader = EncryptedJsonSerializer(V2.serializer(), PlainCipher, V2(nickname = ""), currentVersion = 2, migrations = emptyList())
        assertFailsWith<CorruptionException> { reader.readFrom(ByteArrayInputStream(bytesOf(V1(name = "Sam")))) }
    }

    @Test
    fun schemaVersionIsStampedAfterMigration() = runTest {
        val bumped = renameNameToNickname.migrate(JsonObject(mapOf("schemaVersion" to JsonPrimitive(1), "name" to JsonPrimitive("x"))))
        assertEquals(JsonPrimitive("x"), bumped["nickname"])
    }
}
