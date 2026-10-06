package com.orbo.features.overlay

import com.orbo.features.overlay.state.OverlayController
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class OverlayModule {
    @Binds abstract fun bindOverlayApi(impl: OverlayController): OverlayApi
}
