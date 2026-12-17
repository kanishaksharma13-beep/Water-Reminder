package com.example.waterreminder

import android.content.Context
import java.time.LocalDate
import kotlin.math.ceil
import kotlin.math.max

/**
 * All settings and the daily count live in a private SharedPreferences file on the phone.
 * Nothing is sent anywhere, and backup is disabled in the manifest.
 */
class Prefs(context: Context) {

    private val sp = context.applicationContext
        .getSharedPreferences("water_prefs", Context.MODE_PRIVATE)

    var startHour: Int
        get() = sp.getInt("start_hour", 9)
        set(value) { sp.edit().putInt("start_hour", value).apply() }

    /** 24 means midnight. */
    var endHour: Int
        get() = sp.getInt("end_hour", 24)
        set(value) { sp.edit().putInt("end_hour", value).apply() }

    var targetMl: Int
        get() = sp.getInt("target_ml", 3000)
        set(value) { sp.edit().putInt("target_ml", value).apply() }

    var glassMl: Int
        get() = sp.getInt("glass_ml", 250)
        set(value) { sp.edit().putInt("glass_ml", value).apply() }

    var remindersOn: Boolean
        get() = sp.getBoolean("reminders_on", true)
        set(value) { sp.edit().putBoolean("reminders_on", value).apply() }

    /** Number of glasses needed to reach the daily target. */
    val glasses: Int
        get() = max(1, ceil(targetMl / glassMl.toDouble()).toInt())

    /** Reminders are spread evenly over the active window, one per glass. */
    val intervalMinutes: Int
        get() = max(15, ((endHour - startHour) * 60) / glasses)

    /** Reminder times as minutes since midnight. */
    fun slotMinutes(): List<Int> {
        val start = startHour * 60
        val end = endHour * 60
        val step = intervalMinutes
        val out = ArrayList<Int>()
        var t = start
        while (t < end && out.size < glasses) {
            out.add(t)
            t += step
        }
        return out
    }

    fun drankToday(): Int {
        val savedDay = sp.getString("day", null)
        return if (savedDay == LocalDate.now().toString()) sp.getInt("drank_ml", 0) else 0
    }

    fun addDrink(ml: Int) {
        val total = drankToday() + ml
        sp.edit()
            .putString("day", LocalDate.now().toString())
            .putInt("drank_ml", total)
            .apply()
    }

    fun resetToday() {
        sp.edit()
            .putString("day", LocalDate.now().toString())
            .putInt("drank_ml", 0)
            .apply()
    }
}
