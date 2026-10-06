package com.orbo.shared.profile

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.dataStoreFile
import com.orbo.shared.store.BlobCipher
import com.orbo.shared.store.EncryptedJsonSerializer
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ProfileModule {
    @Provides
    @Singleton
    fun provideSettingsStore(@ApplicationContext context: Context, cipher: BlobCipher): DataStore<SettingsSnapshot> =
        DataStoreFactory.create(
            serializer = EncryptedJsonSerializer(SettingsSnapshot.serializer(), cipher, SettingsSnapshot()),
            // Unreadable store → start empty (fail closed: no consent, no profiles). Never recover plaintext.
            corruptionHandler = ReplaceFileCorruptionHandler { SettingsSnapshot() },
            produceFile = { context.dataStoreFile("settings.orbo") },
        )

    @Provides
    @Singleton
    fun provideProfileRepository(store: DataStore<SettingsSnapshot>): ProfileRepository = DataStoreProfileRepository(store)
}
