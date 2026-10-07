package com.orbo.features.handoff.state

import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.orbo.R
import com.orbo.brain.Policy
import com.orbo.features.guardian.GuardianApi
import com.orbo.features.handoff.platform.ParentUnlock
import com.orbo.features.lock.LockApi
import com.orbo.features.summary.SummaryApi
import com.orbo.shared.profile.KidProfile
import com.orbo.shared.profile.ProfileRepository
import com.orbo.shared.theme.Motion
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** H1 phases: parent home → system unlock → 3-2-1 countdown with Orbo waving → kid home. */
sealed interface HandoffPhase {
    data object Idle : HandoffPhase
    data class Countdown(val profile: KidProfile, val number: Int) : HandoffPhase
}

sealed interface HandoffEvent {
    data class StartKidMode(val profileId: String, val sessionId: String, val nickname: String) : HandoffEvent
    /** Orbo mode cannot start: unlock failed, no consent record (S-05 §5), or a protection is missing (F1). Nothing is logged about the kid. */
    data class Refused(val reason: String) : HandoffEvent
}

@HiltViewModel
class HandoffViewModel @Inject constructor(
    private val unlock: ParentUnlock,
    private val profiles: ProfileRepository,
    private val summaries: SummaryApi,
    private val guardian: GuardianApi,
    private val lock: LockApi,
) : ViewModel() {
    private val _phase = MutableStateFlow<HandoffPhase>(HandoffPhase.Idle)
    val phase: StateFlow<HandoffPhase> = _phase
    private val _events = MutableSharedFlow<HandoffEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<HandoffEvent> = _events

    /** "Hand to {name}" (≤ 3 taps, < 10 s): protections check, unlock, consent check, open the session, count down, start kid mode. */
    fun handOff(activity: FragmentActivity, profile: KidProfile) {
        if (_phase.value != HandoffPhase.Idle) return
        viewModelScope.launch {
            val title = activity.getString(R.string.unlock_title)
            val subtitle = activity.getString(R.string.unlock_start, profile.nickname)
            // F1 step D before E: a missing protection refuses before the credential is asked (S10+ session 2).
            val missing = guardian.missingProtections(activity) + lock.missingProtections()
            if (missing.isNotEmpty()) return@launch refuse("protection_missing:" + missing.sorted().joinToString(","))
            if (!unlock.confirm(activity, title, subtitle)) return@launch refuse("unlock_failed")
            if (profiles.current().consent == null) return@launch refuse("consent_missing")
            val sessionId = summaries.startSession(profile.id, Policy.current.version)
            for (n in 3 downTo 1) {
                _phase.value = HandoffPhase.Countdown(profile, n)
                delay(Motion.COUNTDOWN_STEP_MS)
            }
            _phase.value = HandoffPhase.Idle
            _events.tryEmit(HandoffEvent.StartKidMode(profile.id, sessionId, profile.nickname))
        }
    }

    private fun refuse(reason: String) {
        _phase.value = HandoffPhase.Idle
        _events.tryEmit(HandoffEvent.Refused(reason))
    }
}
