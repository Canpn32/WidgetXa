package com.ornek.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

class BenimWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            widgetGuncelle(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_TIKLA) {
            val prefs = context.getSharedPreferences("widget_prefs", Context.MODE_PRIVATE)
            val yeniSayac = prefs.getInt("sayac", 0) + 1
            prefs.edit().putInt("sayac", yeniSayac).apply()

            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(
                ComponentName(context, BenimWidget::class.java)
            )
            for (id in ids) {
                widgetGuncelle(context, mgr, id, yeniSayac)
            }
        }
    }

    private fun widgetGuncelle(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        sayac: Int? = null
    ) {
        val prefs = context.getSharedPreferences("widget_prefs", Context.MODE_PRIVATE)
        val mevcutSayac = sayac ?: prefs.getInt("sayac", 0)

        val views = RemoteViews(context.packageName, R.layout.widget_tasarim)
        views.setTextViewText(R.id.widget_alt_metin, "Butona basıldıkça say: $mevcutSayac")

        val tiklaIntent = Intent(context, BenimWidget::class.java).apply {
            action = ACTION_TIKLA
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            tiklaIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_buton, pendingIntent)

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    companion object {
        const val ACTION_TIKLA = "com.ornek.widget.ACTION_TIKLA"
    }
}
