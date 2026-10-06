package com.orbo.features.summary.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.dataStoreFile
import com.orbo.features.summary.SummaryApi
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
object SummaryModule {
    @Provides
    @Singleton
    fun provideSummariesStore(@ApplicationContext context: Context, cipher: BlobCipher): DataStore<SummariesSnapshot> =
        DataStoreFactory.create(
            serializer = EncryptedJsonSerializer(SummariesSnapshot.serializer(), cipher, SummariesSnapshot()),
            corruptionHandler = ReplaceFileCorruptionHandler { SummariesSnapshot() }, // unreadable → empty, never plaintext
            produceFile = { context.dataStoreFile("summaries.orbo") },
        )

    @Provides
    @Singleton
    fun provideSessionStore(store: DataStore<SummariesSnapshot>): SessionStore = SessionStore(store)

    @Provides
    @Singleton
    fun provideSummaryApi(store: SessionStore): SummaryApi = store
}
