package com.orbo.features.lock.state

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.orbo.R
import com.orbo.shared.apps.InstalledApp
import com.orbo.shared.apps.InstalledApps
import com.orbo.shared.profile.AgeBand
import com.orbo.shared.profile.KidProfile
import com.orbo.shared.profile.ProfileRepository
import com.orbo.shared.speech.Speaker
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

const val MAX_KID_APPS = 12

data class KidHomeUiState(
    val profile: KidProfile? = null,
    val apps: List<InstalledApp> = emptyList(),
    val greetingPlaying: Boolean = false,
    val speakingApp: String? = null, // package whose name Orbo is saying (4–7 hold-to-hear)
) {
    val isLittle: Boolean get() = profile?.ageBand == AgeBand.little
}

/** K1 state. Speaks only approved copy (`k1_greeting`) and installed app labels; stores nothing. */
@HiltViewModel
class KidHomeViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val profiles: ProfileRepository,
    private val installedApps: InstalledApps,
    private val speaker: Speaker,
) : ViewModel() {
    private val _state = MutableStateFlow(KidHomeUiState())
    val state: StateFlow<KidHomeUiState> = _state
    private var speakJob: Job? = null

    fun load(profileId: String) {
        viewModelScope.launch {
            val profile = profiles.current().profiles.firstOrNull { it.id == profileId } ?: return@launch
            _state.value = KidHomeUiState(profile, installedApps.resolve(profile.allowlist.take(MAX_KID_APPS)))
            if (profile.ageBand == AgeBand.little) {
                _state.value = _state.value.copy(greetingPlaying = true)
                speaker.speak(context.getString(R.string.k1_greeting, profile.nickname))
                _state.value = _state.value.copy(greetingPlaying = false)
            }
        }
    }

    /** 4–7: press-and-hold speaks the app name; it never opens the app (design/v1/README.md K1). */
    fun holdToHear(app: InstalledApp) {
        speakJob?.cancel()
        speakJob = viewModelScope.launch {
            _state.value = _state.value.copy(speakingApp = app.packageName)
            speaker.speak(app.label)
            delay(150)
            _state.value = _state.value.copy(speakingApp = null)
        }
    }

    /** Opens an approved app inside Orbo's (pinned) task; see InstalledApps.launchIntentInCallerTask (SP2). */
    fun launchIntent(app: InstalledApp): Intent? = installedApps.launchIntentInCallerTask(app.packageName)
}
