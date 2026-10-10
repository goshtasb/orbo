package com.orbo.features.kiddevice

import com.orbo.features.kiddevice.state.KidDeviceController
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class KidDeviceModule {
    @Binds abstract fun bindKidDeviceApi(impl: KidDeviceController): KidDeviceApi
}
