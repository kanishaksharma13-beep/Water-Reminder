package com.example.waterreminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Fires at each reminder time: shows the notification, then books the next one. */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (Prefs(context).remindersOn) {
            Reminders.showNotification(context)
        }
        Reminders.scheduleNext(context)
    }
}

/** The "I drank" button on the notification: adds one glass to today's count. */
class DrinkReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prefs = Prefs(context)
        prefs.addDrink(prefs.glassMl)
        Reminders.cancelNotification(context)
    }
}

/** Restores the schedule after a restart or an app update. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Reminders.scheduleNext(context)
    }
}
