package com.example.grabnumberscanner

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.widget.RemoteViews

class ScanWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { manager.updateAppWidget(it, views(context)) }
    }

    companion object {
        private fun views(ctx: Context): RemoteViews =
            RemoteViews(ctx.packageName, R.layout.widget_scan).apply {
                setTextViewText(
                    R.id.widget_label,
                    LocaleStrings.get(Prefs.language(ctx), "tile_label")
                )
                setOnClickPendingIntent(R.id.widget_root, ScanLaunch.pendingIntent(ctx))
            }

        /** Redraws every placed widget, used after the language changes. */
        fun refresh(ctx: Context) {
            val manager = AppWidgetManager.getInstance(ctx)
            val ids = manager.getAppWidgetIds(ComponentName(ctx, ScanWidgetProvider::class.java))
            ids.forEach { manager.updateAppWidget(it, views(ctx)) }
        }
    }
}
