// SPDX-License-Identifier: GPL-3.0-only
package app.tellyscope

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

/** Minimal Obsidian CRT Home Screen Widget for 1-tap Cathode access. */
class CathodeWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        val openIntent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        val pi = PendingIntent.getActivity(context, 0, openIntent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        for (id in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.cathode_widget).apply {
                setOnClickPendingIntent(R.id.cathode_widget_root, pi)
            }
            manager.updateAppWidget(id, views)
        }
    }
}
