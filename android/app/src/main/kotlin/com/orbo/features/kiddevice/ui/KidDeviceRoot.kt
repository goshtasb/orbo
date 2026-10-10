package com.orbo.features.kiddevice.ui

import android.content.Intent
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import com.orbo.R
import com.orbo.features.kiddevice.DeviceRole
import com.orbo.features.kiddevice.KidDeviceApi
import com.orbo.features.kiddevice.KidDeviceState
import com.orbo.features.kiddevice.state.KidDeviceSetupViewModel
import com.orbo.shared.profile.ProfileRepository
import kotlinx.coroutines.launch

/**
 * Kid-device routing for the parent-side host: no role → choice; kid device → PIN gate then the parent panel;
 * [onParentPhone] hands the composition back to the hand-off home (P8). Nothing here reads kid content.
 */
@Composable
fun KidDeviceRoot(kidDevice: KidDeviceApi, profiles: ProfileRepository, activity: FragmentActivity, state: KidDeviceState, onParentPhone: () -> Unit) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    when {
        state.role == null -> {
            val setup = remember { mutableStateOf(false) }
            if (!setup.value) RoleChoiceScreen(onKidDevice = { setup.value = true }, onParentPhone = { scope.launch { kidDevice.setParentPhoneRole(); onParentPhone() } })
            else {
                val vm: KidDeviceSetupViewModel = hiltViewModel()
                val s by vm.state.collectAsState()
                LaunchedEffect(Unit) { vm.load(context) }
                LaunchedEffect(s.done) { if (s.done) kidDevice.homeIntent(context)?.let { activity.startActivity(it); activity.finish() } }
                KidDeviceSetupScreen(s, vm::select, vm::setPin, vm::setPinConfirm, onOpen = { key -> vm.settingsIntent(context, key)?.let { runCatching { activity.startActivity(it) } } }, onStart = vm::start)
                // Protections are granted in system settings; re-read them whenever this screen regains focus.
                androidx.compose.runtime.DisposableEffect(Unit) {
                    val obs = androidx.lifecycle.LifecycleEventObserver { _, e -> if (e == androidx.lifecycle.Lifecycle.Event.ON_RESUME) vm.refresh(context) }
                    activity.lifecycle.addObserver(obs); onDispose { activity.lifecycle.removeObserver(obs) }
                }
            }
        }
        state.role == DeviceRole.kid_device -> {
            val gate = remember { mutableStateOf(kidDevice.isParentWindowOpen()) }
            LaunchedEffect(Unit) {
                if (!gate.value) {
                    val ok = kidDevice.confirmParentPin(activity, context.getString(R.string.kd_pin_prompt_title), context.getString(R.string.kd_pin_enter))
                    if (ok) gate.value = true else { kidDevice.homeIntent(context)?.let { activity.startActivity(it) }; activity.finish() }
                }
            }
            if (gate.value) {
                val nickname = remember { mutableStateOf("") }
                LaunchedEffect(state.profileId) { nickname.value = profiles.current().profiles.firstOrNull { it.id == state.profileId }?.nickname.orEmpty() }
                KidDeviceParentPanel(
                    nickname.value, kidDevice.missingProtections(context),
                    onBackToKid = { scope.launch { kidDevice.homeIntent(context)?.let { activity.startActivity(it); activity.finish() } } },
                    onChangeHome = { runCatching { activity.startActivity(Intent(Settings.ACTION_HOME_SETTINGS)) } },
                    onTurnOff = { scope.launch { kidDevice.disable() } },
                )
            }
        }
        else -> onParentPhone()
    }
}
