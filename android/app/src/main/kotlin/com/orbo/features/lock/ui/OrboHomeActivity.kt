package com.orbo.features.lock.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.orbo.features.lock.state.KidModeState
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * The HOME-role entry point (SP2). With an active session every Home press lands on the kid home; without one
 * it opens the parent app, so the phone is never left without a launcher while Orbo holds the role. After a
 * reboot or crash the session comes from the store ([KidModeState.resume]), so Orbo comes back locked.
 */
@AndroidEntryPoint
class OrboHomeActivity : ComponentActivity() {
    @Inject lateinit var kidMode: KidModeState

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycleScope.launch {
            val active = kidMode.resume()
            val next = if (active != null) {
                Intent(this@OrboHomeActivity, KidActivity::class.java)
                    .putExtra(KidActivity.EXTRA_PROFILE_ID, active.profileId)
                    .putExtra(KidActivity.EXTRA_SESSION_ID, active.sessionId)
                    .putExtra(KidActivity.EXTRA_NICKNAME, active.nickname)
            } else {
                Intent(this@OrboHomeActivity, Class.forName("com.orbo.MainActivity"))
            }
            startActivity(next.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
            finish()
        }
    }
}
