package com.orbo.features.handoff

import com.orbo.features.handoff.platform.RoleAwareParentUnlock
import com.orbo.features.handoff.state.ExitFlow
import com.orbo.features.handoff.platform.ParentUnlock
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class HandoffModule {
    @Binds abstract fun bindParentUnlock(impl: RoleAwareParentUnlock): ParentUnlock
    @Binds abstract fun bindHandoffApi(impl: ExitFlow): HandoffApi
}
