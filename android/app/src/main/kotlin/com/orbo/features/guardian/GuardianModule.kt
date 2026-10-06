package com.orbo.features.guardian

import com.orbo.features.guardian.state.GuardianController
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class GuardianModule {
    @Binds abstract fun bindGuardianApi(impl: GuardianController): GuardianApi
}
