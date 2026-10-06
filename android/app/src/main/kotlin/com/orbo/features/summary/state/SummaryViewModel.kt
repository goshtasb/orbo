package com.orbo.features.summary.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.orbo.features.summary.SessionRecord
import com.orbo.features.summary.data.SessionStore
import com.orbo.shared.apps.InstalledApp
import com.orbo.shared.apps.InstalledApps
import com.orbo.shared.profile.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AppUsage(val app: InstalledApp?, val packageName: String, val minutes: Int, val fraction: Float)

data class SummaryUiState(
    val session: SessionRecord? = null,
    val nickname: String = "",
    val apps: List<AppUsage> = emptyList(),
)

/** P9 state: one session's events, app minutes and parent feedback. No content exists to show (Invariant 3). */
@HiltViewModel
class SummaryViewModel @Inject constructor(
    private val store: SessionStore,
    private val profiles: ProfileRepository,
    private val installedApps: InstalledApps,
) : ViewModel() {
    private val _state = MutableStateFlow(SummaryUiState())
    val state: StateFlow<SummaryUiState> = _state

    fun load(sessionId: String) {
        combine(store.sessions(), profiles.snapshot) { sessions, settings ->
            val session = sessions.firstOrNull { it.id == sessionId } ?: return@combine SummaryUiState()
            val nickname = settings.profiles.firstOrNull { it.id == session.profileId }?.nickname ?: ""
            val top = session.appMillis.values.maxOrNull()?.takeIf { it > 0 } ?: 1L
            val apps = session.appMillis.entries.sortedByDescending { it.value }.map { (pkg, ms) ->
                AppUsage(installedApps.lookup(pkg), pkg, (ms / 60_000L).toInt(), ms.toFloat() / top)
            }
            SummaryUiState(session, nickname, apps)
        }.onEach { _state.value = it }.launchIn(viewModelScope)
    }

    fun setFeedback(eventId: String, feedback: String?) {
        viewModelScope.launch { store.setFeedback(eventId, feedback) }
    }

    fun appLabel(packageName: String): String = installedApps.label(packageName)
}
