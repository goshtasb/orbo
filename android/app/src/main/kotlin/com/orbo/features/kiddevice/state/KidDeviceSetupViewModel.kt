package com.orbo.features.kiddevice.state

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.orbo.features.kiddevice.KidDeviceApi
import com.orbo.features.lock.LockApi
import com.orbo.shared.profile.KidProfile
import com.orbo.shared.profile.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class KidDeviceSetupUiState(
    val profiles: List<KidProfile> = emptyList(),
    val selectedId: String? = null,
    val pin: String = "",
    val pinConfirm: String = "",
    val missing: Set<String> = setOf("home_role", "accessibility", "overlay"),
    val done: Boolean = false,
) {
    val pinValid: Boolean get() = pin.length in 4..6 && pin.all { it.isDigit() }
    val pinsMatch: Boolean get() = pinValid && pin == pinConfirm
    val canStart: Boolean get() = selectedId != null && pinsMatch && missing.isEmpty()
}

/** Kid-device setup (PRD v2 S1.2 pick, S1.4 PIN, S1.5 walkthrough subset for K1). Consent comes from the seed until P2 exists. */
@HiltViewModel
class KidDeviceSetupViewModel @Inject constructor(
    private val profiles: ProfileRepository,
    private val kidDevice: KidDeviceApi,
    private val lock: LockApi,
    private val pins: ParentPinHasher,
) : ViewModel() {
    private val _state = MutableStateFlow(KidDeviceSetupUiState())
    val state: StateFlow<KidDeviceSetupUiState> = _state

    fun load(context: Context) {
        viewModelScope.launch {
            val list = profiles.current().profiles
            _state.value = _state.value.copy(profiles = list, selectedId = _state.value.selectedId ?: list.firstOrNull()?.id, missing = kidDevice.missingProtections(context))
        }
    }

    fun select(id: String) { _state.value = _state.value.copy(selectedId = id) }
    fun setPin(v: String) { if (v.length <= 6 && v.all { it.isDigit() }) _state.value = _state.value.copy(pin = v) }
    fun setPinConfirm(v: String) { if (v.length <= 6 && v.all { it.isDigit() }) _state.value = _state.value.copy(pinConfirm = v) }
    fun refresh(context: Context) { _state.value = _state.value.copy(missing = kidDevice.missingProtections(context)) }

    /** Where each protection is granted; the screen says why first (S1.5). */
    fun settingsIntent(context: Context, key: String): Intent? = when (key) {
        "home_role" -> lock.requestHomeRoleIntent()
        "accessibility" -> Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
        "overlay" -> Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + context.packageName))
        else -> null
    }

    fun start() {
        val s = _state.value
        val id = s.selectedId ?: return
        if (!s.canStart || !pins.isValidFormat(s.pin)) return
        viewModelScope.launch { kidDevice.enroll(id, s.pin); _state.value = _state.value.copy(done = true) }
    }
}
