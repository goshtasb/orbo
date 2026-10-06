package com.orbo.shared.profile

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Release: no seed data, ever. Profiles and consent come only from the parent through setup. */
@Module
@InstallIn(SingletonComponent::class)
object ReleaseSeedModule {
    @Provides
    @Singleton
    fun provideSeeder(): ProfileSeeder = object : ProfileSeeder {
        override suspend fun seedIfEmpty(repository: ProfileRepository) = Unit
    }
}
