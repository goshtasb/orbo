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

/** The `settings` store snapshot (data-model.md): consent, profiles, policy version seen. */
@Serializable
data class SettingsSnapshot(
    val schemaVersion: Int = 1,
    val consent: ConsentRecord? = null,
    val profiles: List<KidProfile> = emptyList(),
    val policyVersion: String? = null,
)
