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
            val devApps = setOf("com.sec.android.app.popupcalculator", "com.google.android.calculator", "com.android.calculator2",
                "com.sec.android.app.clockpackage", "com.google.android.deskclock")
            repository.upsert(KidProfile("seed-sam", "Sam", AgeBand.little, devApps))
            repository.upsert(KidProfile("seed-maya", "Maya", AgeBand.big, devApps))
        }
    }
}
