package com.orbo.debugcapture

import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast
import com.orbo.brain.Brain
import com.orbo.features.guardian.state.GuardianController
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/** DEBUG ONLY Quick Settings tile: tap while the tester is on a real app screen to capture it (debug manifest). */
@AndroidEntryPoint
class CaptureTileService : TileService() {
    @Inject lateinit var guardian: GuardianController // active = Orbo mode is on = capture refused
    @Inject lateinit var brain: Brain

    override fun onStartListening() {
        super.onStartListening()
        qsTile?.apply { state = if (guardian.isActive) Tile.STATE_UNAVAILABLE else Tile.STATE_INACTIVE; label = "Orbo capture"; updateTile() }
    }

    override fun onClick() {
        DebugCapture(this, guardian, brain, CapturePrefs(this)).capture { result ->
            Toast.makeText(this, result, Toast.LENGTH_LONG).show()
        }
    }
}
