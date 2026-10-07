package com.orbo.shared.profile

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * DEBUG ONLY. Until setup (P1–P7, Round 2) exists, a developer phone gets the two kids from the approved
 * mock and a consent record marked as a development seed, so H1 → K1 → P9 can be exercised. The release
 * source set binds a no-op seeder: a real parent always goes through consent (S-05 §5).
 */
@Module
@InstallIn(SingletonComponent::class)
object DebugSeedModule {
    @Provides
    @Singleton
    fun provideSeeder(): ProfileSeeder = object : ProfileSeeder {
        override suspend fun seedIfEmpty(repository: ProfileRepository) {
            if (repository.current().profiles.isNotEmpty()) return
            repository.recordConsent(ConsentRecord("debug-seed", System.currentTimeMillis(), "debug-seed"))
            // Calculator / clock package ids of common OEMs: whichever is installed appears on K1 (InstalledApps filters).
            // End-to-end goal on the S10+ (2026-10-07): Chrome (adult search → step-in) with google.com allowed, YouTube Kids (no false step-ins).
            val devApps = setOf("com.sec.android.app.popupcalculator", "com.google.android.calculator", "com.android.calculator2",
                "com.sec.android.app.clockpackage", "com.google.android.deskclock",
                "com.android.chrome", "com.google.android.apps.youtube.kids",
                // staged stranger-contact chat between our own phones (R12): whichever SMS app is installed
                "com.samsung.android.messaging", "com.google.android.apps.messaging")
            val devSites = setOf("google.com")
            repository.upsert(KidProfile("seed-sam", "Sam", AgeBand.little, devApps, allowedSites = devSites))
            repository.upsert(KidProfile("seed-maya", "Maya", AgeBand.big, devApps, allowedSites = devSites))
        }
    }
}
