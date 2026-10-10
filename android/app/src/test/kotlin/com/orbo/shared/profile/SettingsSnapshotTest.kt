package com.orbo.shared.profile

import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Additive fields keep schemaVersion 1: a stored snapshot without them decodes with defaults (ADR-010 migrations untouched). */
class SettingsSnapshotTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun oldSnapshotWithoutNewFieldsDecodes() {
        val old = """{"schemaVersion":1,"profiles":[{"id":"sam","nickname":"Sam","ageBand":"little","allowlist":["a"]}]}"""
        val s = json.decodeFromString(SettingsSnapshot.serializer(), old)
        assertNull(s.activeSession)
        assertEquals(emptySet(), s.profiles.single().allowedSites)
        assertNull(s.deviceRole); assertNull(s.kidDeviceProfileId); assertNull(s.parentPin)
    }

    @Test
    fun activeSessionAndAllowedSitesRoundTrip() {
        val s = SettingsSnapshot(
            profiles = listOf(KidProfile("sam", "Sam", AgeBand.little, setOf("com.android.chrome"), allowedSites = setOf("google.com"))),
            activeSession = ActiveSession("sam", "s1", "Sam", 42L),
        )
        assertEquals(s, json.decodeFromString(SettingsSnapshot.serializer(), json.encodeToString(SettingsSnapshot.serializer(), s)))
    }
}
