package com.dinopet.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

class DinoWidgetProvider : AppWidgetProvider() {

    companion object {
        const val PREFS = "dino_widget_prefs"
        const val ACTION_FEED = "com.dinopet.widget.ACTION_FEED"
        const val ACTION_WATER = "com.dinopet.widget.ACTION_WATER"
        const val ACTION_PLAY = "com.dinopet.widget.ACTION_PLAY"
        const val ACTION_ROUTINE = "com.dinopet.widget.ACTION_ROUTINE"
        const val ACTION_TAP_PET = "com.dinopet.widget.ACTION_TAP_PET"

        private val ROUTINES = listOf("CLEANING", "COOKING", "DANCING", "READING", "LIGHTING_FIRE", "SLEEPING")
        private val ROUTINE_LABELS = mapOf(
            "CLEANING" to "Уборка",
            "COOKING" to "Готовка",
            "DANCING" to "Танцы",
            "READING" to "Чтение",
            "LIGHTING_FIRE" to "Камин",
            "SLEEPING" to "Сон"
        )

        fun updateAll(context: Context) {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(ComponentName(context, DinoWidgetProvider::class.java))
            for (id in ids) {
                updateWidget(context, mgr, id)
            }
        }

        fun updateWidget(context: Context, mgr: AppWidgetManager, widgetId: Int) {
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val now = System.currentTimeMillis()
            val installedAt = prefs.getLong("installedAt", now).also {
                if (!prefs.contains("installedAt")) prefs.edit().putLong("installedAt", now).apply()
            }
            val hunger = prefs.getInt("hunger", 82)
            val thirst = prefs.getInt("thirst", 78)
            val funLevel = prefs.getInt("fun", 85)
            val routine = prefs.getString("routine", "CLEANING") ?: "CLEANING"
            val fallenUntil = prefs.getLong("fallenUntil", 0L)
            val fallen = now < fallenUntil

            val avg = (hunger + thirst + funLevel) / 3
            val mood = when {
                fallen -> "ANGRY"
                hunger < 30 || thirst < 30 -> "ANGRY"
                avg < 55 -> "SAD"
                else -> "HAPPY"
            }
            val moodText = when (mood) {
                "ANGRY" -> if (fallen) "Ой! Осторожнее!" else "Злой"
                "SAD" -> "Грустный"
                else -> "Весёлый"
            }

            val totalMin = (now - installedAt) / 60000L
            val days = totalMin / (60 * 24)
            val hours = (totalMin / 60) % 24
            val mins = totalMin % 60
            val ageText = if (days > 0) "${days}д ${hours}ч" else "${hours}ч ${mins}м"

            val views = RemoteViews(context.packageName, R.layout.widget_dino)
            views.setTextViewText(R.id.tv_status, "$moodText • ${ROUTINE_LABELS[routine] ?: "Дома"}")
            views.setTextViewText(R.id.tv_age, ageText)
            views.setTextViewText(R.id.tv_stats, "🍖 $hunger%   💧 $thirst%   🎾 $funLevel%")
            views.setImageViewBitmap(R.id.iv_scene, DinoWidgetRenderer.render(mood, routine, fallen))

            // Interactive button intents
            views.setOnClickPendingIntent(R.id.btn_feed, actionIntent(context, ACTION_FEED, 1))
            views.setOnClickPendingIntent(R.id.btn_water, actionIntent(context, ACTION_WATER, 2))
            views.setOnClickPendingIntent(R.id.btn_play, actionIntent(context, ACTION_PLAY, 3))
            views.setOnClickPendingIntent(R.id.btn_routine, actionIntent(context, ACTION_ROUTINE, 4))
            views.setOnClickPendingIntent(R.id.iv_scene, actionIntent(context, ACTION_TAP_PET, 5))

            // Tap header to open full interactive app
            val openApp = Intent(context, MainActivity::class.java)
            val openPi = PendingIntent.getActivity(
                context, 10, openApp,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.tv_status, openPi)

            mgr.updateAppWidget(widgetId, views)
        }

        private fun actionIntent(context: Context, action: String, reqCode: Int): PendingIntent {
            val intent = Intent(context, DinoWidgetProvider::class.java).apply { this.action = action }
            return PendingIntent.getBroadcast(
                context, reqCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
    }

    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) {
        for (id in ids) {
            updateWidget(context, mgr, id)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val ed = prefs.edit()
        when (intent.action) {
            ACTION_FEED -> {
                ed.putInt("hunger", (prefs.getInt("hunger", 82) + 15).coerceAtMost(100))
                ed.putLong("fallenUntil", 0L).apply()
                updateAll(context)
            }
            ACTION_WATER -> {
                ed.putInt("thirst", (prefs.getInt("thirst", 78) + 15).coerceAtMost(100))
                ed.putLong("fallenUntil", 0L).apply()
                updateAll(context)
            }
            ACTION_PLAY -> {
                ed.putInt("fun", (prefs.getInt("fun", 85) + 15).coerceAtMost(100))
                ed.putLong("fallenUntil", 0L).apply()
                updateAll(context)
            }
            ACTION_ROUTINE -> {
                val cur = prefs.getString("routine", "CLEANING") ?: "CLEANING"
                val next = ROUTINES[(ROUTINES.indexOf(cur) + 1) % ROUTINES.size]
                ed.putString("routine", next).putLong("fallenUntil", 0L).apply()
                updateAll(context)
            }
            ACTION_TAP_PET -> {
                ed.putLong("fallenUntil", System.currentTimeMillis() + 3000L).apply()
                updateAll(context)
            }
        }
    }
}
