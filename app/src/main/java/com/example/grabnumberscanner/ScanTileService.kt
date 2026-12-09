package com.example.grabnumberscanner

import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.annotation.RequiresApi

@RequiresApi(Build.VERSION_CODES.N)
class ScanTileService : TileService() {

    override fun onStartListening() {
        qsTile?.apply {
            label = LocaleStrings.get(Prefs.language(this@ScanTileService), "tile_label")
            state = Tile.STATE_INACTIVE
            updateTile()
        }
    }

    @Suppress("DEPRECATION")
    override fun onClick() {
        val intent = ScanLaunch.intent(this)
        if (Build.VERSION.SDK_INT >= 34) {
            startActivityAndCollapse(ScanLaunch.pendingIntent(this))
        } else {
            startActivityAndCollapse(intent)
        }
    }
}

object ScanLaunch {
    fun intent(ctx: android.content.Context): Intent =
        Intent(ctx, MainActivity::class.java).addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        )

    fun pendingIntent(ctx: android.content.Context): PendingIntent =
        PendingIntent.getActivity(
            ctx, 0, intent(ctx),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
}
