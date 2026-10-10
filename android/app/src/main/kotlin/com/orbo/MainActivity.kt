package com.orbo

import android.os.Bundle
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import android.content.Intent
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import com.orbo.features.handoff.state.HandoffEvent
import com.orbo.features.handoff.state.HandoffPhase
import com.orbo.features.handoff.state.HandoffViewModel
import com.orbo.features.handoff.state.ParentHomeViewModel
import com.orbo.features.handoff.ui.CountdownScreen
import com.orbo.features.handoff.ui.ParentHomeScreen
import com.orbo.features.handoff.ui.Refusal
import com.orbo.features.handoff.ui.refusalMessage
import com.orbo.features.lock.LockApi
import com.orbo.features.summary.state.SummaryViewModel
import com.orbo.features.summary.ui.SummaryScreen
import com.orbo.shared.theme.OrboTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Parent-side host (composition root). Routes: P8 home → H1 countdown → kid mode (KidActivity); P8 → P9.
 * FragmentActivity because the system BiometricPrompt requires it (S-06 §2).
 */
@AndroidEntryPoint
class MainActivity : FragmentActivity() {
    @Inject lateinit var lock: LockApi
    @Inject lateinit var kidDevice: com.orbo.features.kiddevice.KidDeviceApi
    @Inject lateinit var profiles: com.orbo.shared.profile.ProfileRepository
    private val handoff: HandoffViewModel by viewModels()
    private val summaryToOpen = mutableStateOf<String?>(null)
    private val refusal = mutableStateOf<Refusal?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        summaryToOpen.value = intent.getStringExtra("summaryId")
        setContent {
            OrboTheme {
                // Amendment 003: one APK, two roles. The hand-off home (P8) is the parent-phone role; the kid-device role gets its own root.
                val role by kidDevice.state.collectAsState(initial = null)
                val r = role
                when {
                    r == null -> Unit // store not read yet
                    r.role == com.orbo.features.kiddevice.DeviceRole.parent_phone -> ParentRoot()
                    else -> com.orbo.features.kiddevice.ui.KidDeviceRoot(kidDevice, profiles, this, r, onParentPhone = {})
                }
            }
        }
    }

    /** X1 ends in P9: the exit flow re-delivers this running activity an intent carrying the session id. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.getStringExtra("summaryId")?.let { summaryToOpen.value = it }
    }

    @Composable
    private fun ParentRoot() {
        var summaryId by summaryToOpen // X1 lands on P9 (set on create and on new intents)
        val phase by handoff.phase.collectAsState()
        LaunchedEffect(Unit) {
            handoff.events.collect { event ->
                when (event) {
                    is HandoffEvent.StartKidMode -> startActivity(lock.kidModeIntent(this@MainActivity, event.profileId, event.sessionId, event.nickname))
                    // The parent stays on P8 and reads why (F1 step D). The reason is a fixed token (never kid data).
                    is HandoffEvent.Refused -> { Log.i("Orbo", "hand-off refused: ${event.reason}"); refusal.value = refusalMessage(this@MainActivity, event.reason) }
                }
            }
        }
        when (val p = phase) {
            is HandoffPhase.Countdown -> CountdownScreen(p.profile.nickname, p.number)
            HandoffPhase.Idle -> {
                val id = summaryId
                if (id != null) {
                    val vm: SummaryViewModel = hiltViewModel()
                    LaunchedEffect(id) { vm.load(id) }
                    val state by vm.state.collectAsState()
                    BackHandler { summaryId = null }
                    SummaryScreen(state, vm::appLabel, onBack = { summaryId = null }, onFeedback = vm::setFeedback)
                } else {
                    val vm: ParentHomeViewModel = hiltViewModel()
                    val state by vm.state.collectAsState()
                    ParentHomeScreen(
                        state, onTab = vm::selectTab,
                        onHandOff = { kid -> handoff.handOff(this@MainActivity, kid.profile) },
                        onOpenSession = { summaryId = it.id }, onDismissQsOffer = vm::dismissQsOffer,
                        message = refusal.value?.text,
                        messageAction = refusal.value?.settings?.let { getString(R.string.handoff_open_settings) },
                        onMessageAction = { refusal.value?.settings?.let { runCatching { startActivity(it) } } },
                        onMessageShown = { refusal.value = null },
                    )
                }
            }
        }
    }
}
