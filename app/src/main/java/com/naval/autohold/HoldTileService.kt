package com.naval.autohold

import android.content.Intent
import android.provider.Settings
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

class HoldTileService : TileService() {
    override fun onStartListening() {
        listening = this
        updateTile(HoldAccessibilityService.isActive())
    }

    override fun onStopListening() {
        if (listening === this) listening = null
    }

    override fun onClick() {
        if (!HoldAccessibilityService.isAvailable()) {
            startActivityAndCollapse(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            return
        }
        if (HoldAccessibilityService.isActive()) {
            HoldAccessibilityService.toggle()
            updateTile(false)
        } else {
            startActivityAndCollapse(
                Intent(this, StartHoldActivity::class.java).addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS
                )
            )
        }
    }

    private fun updateTile(active: Boolean) {
        qsTile?.apply {
            state = if (active) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
            updateTile()
        }
    }

    companion object {
        private var listening: HoldTileService? = null

        fun setActive(active: Boolean) {
            listening?.updateTile(active)
        }
    }
}
