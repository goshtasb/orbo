package com.orbo.features.lock.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.orbo.features.lock.LockApi
import com.orbo.features.lock.state.KidHomeViewModel
import com.orbo.shared.theme.OrboTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/** Kid mode host: immersive (no status bar, no settings), K1 only for now. Launcher role and pinning come with SP2. */
@AndroidEntryPoint
class KidActivity : ComponentActivity() {
    private val viewModel: KidHomeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
        val profileId = intent.getStringExtra(EXTRA_PROFILE_ID) ?: return finish()
        viewModel.load(profileId)
        setContent {
            OrboTheme {
                val state by viewModel.state.collectAsState()
                KidHomeScreen(
                    state,
                    onOpen = { app -> viewModel.launchIntent(app)?.let(::startActivity) },
                    onHold = viewModel::holdToHear,
                    onOrboTap = { /* K3 Ask Orbo: overlay + ask features (HANDOFF §3 step 4, next cluster) */ },
                )
            }
        }
    }

    companion object {
        const val EXTRA_PROFILE_ID = "profileId"
        const val EXTRA_SESSION_ID = "sessionId"
    }
}

class LockApiImpl @Inject constructor() : LockApi {
    override fun kidModeIntent(context: Context, profileId: String, sessionId: String): Intent =
        Intent(context, KidActivity::class.java)
            .putExtra(KidActivity.EXTRA_PROFILE_ID, profileId)
            .putExtra(KidActivity.EXTRA_SESSION_ID, sessionId)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
}
