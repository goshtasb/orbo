package com.orbo.features.lock

import com.orbo.features.lock.ui.LockApiImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class LockModule {
    @Binds abstract fun bindLockApi(impl: LockApiImpl): LockApi
}
