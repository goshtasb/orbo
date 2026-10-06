package com.orbo.shared.brain

import com.orbo.brain.AskGate
import com.orbo.brain.Brain
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * The one binding to the brain (S-01 §2.4): features inject [Brain] and [AskGate] from here and never
 * re-implement a threshold, category, keyword or Orbo line (Invariant 1, One Home).
 * Rules only: no model detector is wired in v1 (ADR-005 §8; a `Detector` would be added here, never in a feature).
 */
@Module
@InstallIn(SingletonComponent::class)
object BrainModule {
    @Provides
    @Singleton
    fun provideBrain(): Brain = Brain()

    @Provides
    @Singleton
    fun provideAskGate(brain: Brain): AskGate = AskGate(brain)
}
