package me.nya_n.kanitile

import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

class KaniTileService : TileService() {

    private val uri = Settings.Global.getUriFor(Settings.Global.ADB_ENABLED)

    private val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) {
            refresh()
        }
    }

    private val isOn: Boolean
        get() = Settings.Global.getInt(
            contentResolver,
            Settings.Global.ADB_ENABLED, 0
        ) == 1

    override fun onStartListening() {
        contentResolver.registerContentObserver(uri, false, observer)
        refresh()
    }

    override fun onStopListening() {
        contentResolver.unregisterContentObserver(observer)
    }

    override fun onClick() {
        if (isSecure) return
        Settings.Global.putInt(
            contentResolver,
            Settings.Global.ADB_ENABLED,
            if (isOn) 0 else 1
        )
        refresh()
    }

    private fun refresh() {
        qsTile?.apply {
            state = when {
                isSecure -> Tile.STATE_UNAVAILABLE
                isOn -> Tile.STATE_ACTIVE
                else -> Tile.STATE_INACTIVE
            }
            updateTile()
        }
    }
}