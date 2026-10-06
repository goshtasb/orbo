package com.orbo.features.ask

import android.content.Context
import com.orbo.features.ask.platform.AndroidSpeechListener
import com.orbo.features.ask.state.AskCoordinator
import com.orbo.features.ask.state.SpeechListener
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AskModule {
    @Provides @Singleton fun provideListener(@ApplicationContext context: Context): SpeechListener = AndroidSpeechListener(context)
    @Provides @Singleton fun provideAskApi(coordinator: AskCoordinator): AskApi = coordinator
}
