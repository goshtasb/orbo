package com.orbo.features.handoff.state

import android.content.Intent
import android.util.Log
import androidx.fragment.app.FragmentActivity
import com.orbo.R
import com.orbo.features.handoff.HandoffApi
import com.orbo.features.handoff.platform.ParentUnlock
import com.orbo.features.summary.SummaryApi
import javax.inject.Inject
import javax.inject.Singleton

/** X1 Exit (docs/architecture/flows.md F4): credential → lock off (SP2) → P9 for this session. */
@Singleton
class ExitFlow @Inject constructor(private val unlock: ParentUnlock, private val summaries: SummaryApi) : HandoffApi {
    override suspend fun requestExit(activity: FragmentActivity, sessionId: String): Boolean {
        Log.i("OrboExit", "exit requested")
        val ok = unlock.confirm(activity, activity.getString(R.string.unlock_title), activity.getString(R.string.unlock_exit))
        Log.i("OrboExit", if (ok) "exit confirmed" else "exit cancelled")
        if (!ok) return false
        summaries.endSession(sessionId, "parent_exit")
        activity.startActivity(
            Intent(activity, Class.forName("com.orbo.MainActivity")).putExtra(EXTRA_SUMMARY_ID, sessionId)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
        )
        activity.finish()
        return true
    }

    companion object {
        const val EXTRA_SUMMARY_ID = "summaryId"
    }
}
