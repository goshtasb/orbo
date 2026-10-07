package com.orbo.shared.store

import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.fragment.app.FragmentActivity
import com.orbo.features.handoff.state.HandoffEvent
import com.orbo.features.handoff.state.HandoffViewModel
import com.orbo.shared.profile.AgeBand
import com.orbo.shared.profile.ConsentRecord
import com.orbo.shared.profile.DataStoreProfileRepository
import com.orbo.shared.profile.KidProfile
import com.orbo.shared.profile.SettingsSnapshot
import com.orbo.testing.FakeGuardian
import com.orbo.testing.FakeLock
import com.orbo.testing.FakeSummaries
import com.orbo.testing.FakeUnlock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import java.security.GeneralSecurityException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** A cipher whose key "changed": every decrypt fails the way AES-GCM does after a Keystore key loss. */
private class LostKeyCipher : BlobCipher {
    override fun encrypt(plain: ByteArray) = plain
    override fun decrypt(blob: ByteArray): ByteArray = throw GeneralSecurityException("tag mismatch")
}

/** ADR-010 condition 2: key loss wipes the store and sends the parent back to setup; never a crash, never an allow. */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class StoreKeyLossTest {
    @get:Rule val folder = TemporaryFolder()
    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() { Dispatchers.setMain(dispatcher) }
    @After fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun unreadableStoreBecomesEmptyAndHandOffIsRefused() = runTest(dispatcher) {
        val file = folder.newFile("settings.orbo")
        // A previously written snapshot (plain bytes here) that the new key can no longer read.
        file.writeBytes("""{"schemaVersion":1,"consent":{"version":"1","acceptedAtEpochMs":0,"noticeHash":"h"},"profiles":[]}""".encodeToByteArray())
        val store = DataStoreFactory.create(
            serializer = EncryptedJsonSerializer(SettingsSnapshot.serializer(), LostKeyCipher(), SettingsSnapshot()),
            corruptionHandler = ReplaceFileCorruptionHandler { SettingsSnapshot() },
            scope = this, produceFile = { file },
        )
        val repo = DataStoreProfileRepository(store)
        val snapshot = repo.current() // must not throw
        assertEquals(SettingsSnapshot(), snapshot) // wiped: no consent, no profiles → setup again
        val summaries = FakeSummaries()
        val vm = HandoffViewModel(FakeUnlock(true), repo, summaries, FakeGuardian(), FakeLock())
        val events = ArrayList<HandoffEvent>()
        val job = launch { vm.events.collect { events += it } }
        vm.handOff(Robolectric.buildActivity(FragmentActivity::class.java).get(), KidProfile("sam", "Sam", AgeBand.little))
        advanceUntilIdle()
        assertEquals(listOf<HandoffEvent>(HandoffEvent.Refused("consent_missing")), events) // never allow
        assertTrue(summaries.started.isEmpty())
        job.cancel()
        // The wiped store accepts new consent and profiles afterwards.
        repo.recordConsent(ConsentRecord("1", 1L, "h"))
        assertEquals("1", repo.current().consent?.version)
        store.updateData { it } // flush
    }
}
