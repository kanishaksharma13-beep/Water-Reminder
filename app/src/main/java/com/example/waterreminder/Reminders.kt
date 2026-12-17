package com.example.waterreminder

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
import java.time.LocalDateTime
import java.time.ZoneId

object Reminders {

    private const val CHANNEL_ID = "water_reminders"
    private const val NOTIFICATION_ID = 1

    private val messages = listOf(
        "Time for a glass of water. Warm water counts.",
        "Water break. A cup of warm water or herbal tea works too.",
        "Small, steady sips add up. Have a glass now.",
        "Pause and drink some water."
    )

    fun ensureChannel(context: Context) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (nm.getNotificationChannel(CHANNEL_ID) == null) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Water reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            channel.description = "Reminders to drink water"
            nm.createNotificationChannel(channel)
        }
    }

    fun canNotify(context: Context): Boolean {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        return nm.areNotificationsEnabled()
    }

    /**
     * Schedules the next single reminder. Uses an inexact alarm, which needs no special
     * permission. It may arrive a few minutes late while the phone is idle, which is fine here.
     */
    fun scheduleNext(context: Context) {
        val prefs = Prefs(context)
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pending = alarmIntent(context)
        if (!prefs.remindersOn) {
            am.cancel(pending)
            return
        }
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextTriggerMillis(prefs), pending)
    }

    fun showNotification(context: Context) {
        ensureChannel(context)
        if (!canNotify(context)) return

        val prefs = Prefs(context)
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE

        val openApp = PendingIntent.getActivity(
            context, 1, Intent(context, MainActivity::class.java), flags
        )
        val drank = PendingIntent.getBroadcast(
            context, 2, Intent(context, DrinkReceiver::class.java), flags
        )

        val text = messages.random() +
            " (" + prefs.drankToday() + " of " + prefs.targetMl + " ml today)"

        val action = Notification.Action.Builder(
            Icon.createWithResource(context, R.drawable.ic_drop),
            "I drank " + prefs.glassMl + " ml",
            drank
        ).build()

        val notification = Notification.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_drop)
            .setContentTitle("Drink water")
            .setContentText(text)
            .setStyle(Notification.BigTextStyle().bigText(text))
            .setCategory(Notification.CATEGORY_REMINDER)
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .addAction(action)
            .build()

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIFICATION_ID, notification)
    }

    fun cancelNotification(context: Context) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.cancel(NOTIFICATION_ID)
    }

    private fun alarmIntent(context: Context): PendingIntent {
        return PendingIntent.getBroadcast(
            context,
            0,
            Intent(context, ReminderReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun nextTriggerMillis(prefs: Prefs): Long {
        val zone = ZoneId.systemDefault()
        val now = LocalDateTime.now()
        // A small margin stops the slot that just fired from being picked again.
        val threshold = now.plusSeconds(20)
        val slots = prefs.slotMinutes()

        for (dayOffset in 0L..1L) {
            val date = now.toLocalDate().plusDays(dayOffset)
            for (minute in slots) {
                val at = date.atTime(minute / 60, minute % 60)
                if (at.isAfter(threshold)) {
                    return at.atZone(zone).toInstant().toEpochMilli()
                }
            }
        }
        // Only reached if no valid slots exist; check again in an hour.
        return System.currentTimeMillis() + 60L * 60L * 1000L
    }
}
