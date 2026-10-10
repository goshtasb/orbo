package com.orbo.shared.profile

import kotlinx.serialization.Serializable

/** Age bands are the brain's band ids (brain-lab/data/taxonomy.yaml). */
@Serializable
enum class AgeBand { little, big }

/** docs/architecture/data-model.md KidProfile. No last name, birthday, photo or school, ever (PRD S1.2). */
@Serializable
data class KidProfile(
    val id: String,
    val nickname: String,
    val ageBand: AgeBand,
    val allowlist: Set<String> = emptySet(),
    val cloudHelp: Boolean = false,
    val sessionLimitMin: Int? = null,
    val allowedSites: Set<String> = emptySet(), // browser hosts the kid may open (R1 allowlist mode); empty = none
) {
    init {
        require(nickname.length in 1..20) { "nickname must be 1–20 characters" }
    }
}

/** data-model.md ConsentRecord. Without one, Orbo mode cannot start (S-05 §5). */
@Serializable
data class ConsentRecord(
    val version: String,
    val acceptedAtEpochMs: Long,
    val noticeHash: String,
    val trainingOptIn: Boolean = false,
)

/** The running Orbo mode session, persisted so a reboot or crash comes back locked (lock-escape rows 10–11). */
@Serializable
data class ActiveSession(val profileId: String, val sessionId: String, val nickname: String, val startedAtEpochMs: Long)

/** PRD v2 S1.4: the parent PIN is stored only as a salted hash inside the Keystore-backed settings store (ADR-010). */
@Serializable
data class ParentPin(val hashHex: String, val saltHex: String, val iterations: Int)

/**
 * The `settings` store snapshot (data-model.md): consent, profiles, policy version seen, active session, and since
 * amendment 003 the device role (`parent_phone` | `kid_device`), the kid this device belongs to, and the parent PIN.
 */
@Serializable
data class SettingsSnapshot(
    val schemaVersion: Int = 1,
    val consent: ConsentRecord? = null,
    val profiles: List<KidProfile> = emptyList(),
    val policyVersion: String? = null,
    val activeSession: ActiveSession? = null,
    val deviceRole: String? = null,
    val kidDeviceProfileId: String? = null,
    val parentPin: ParentPin? = null,
)
