package com.example.waterreminder

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.text.InputType
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

class MainActivity : Activity() {

    private lateinit var prefs: Prefs
    private lateinit var progressText: TextView
    private lateinit var summaryText: TextView
    private lateinit var startField: EditText
    private lateinit var endField: EditText
    private lateinit var targetField: EditText
    private lateinit var glassField: EditText
    private lateinit var remindersSwitch: Switch

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = Prefs(this)
        Reminders.ensureChannel(this)
        buildUi()
        askForNotificationPermission()
        Reminders.scheduleNext(this)
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(16), dp(20), dp(24))
        }

        progressText = TextView(this).apply { textSize = 24f }
        root.addView(progressText)

        root.addView(button("I drank a glass") {
            prefs.addDrink(prefs.glassMl)
            refresh()
        })
        root.addView(button("Reset today's count") {
            prefs.resetToday()
            refresh()
        })

        summaryText = TextView(this).apply { setPadding(0, dp(20), 0, dp(4)) }
        root.addView(summaryText)

        startField = addField(root, "Start hour (0-23)", prefs.startHour)
        endField = addField(root, "End hour (1-24, where 24 is midnight)", prefs.endHour)
        targetField = addField(root, "Daily target (ml)", prefs.targetMl)
        glassField = addField(root, "Glass size (ml)", prefs.glassMl)

        remindersSwitch = Switch(this).apply {
            text = "Reminders on"
            isChecked = prefs.remindersOn
            setPadding(0, dp(12), 0, dp(12))
        }
        root.addView(remindersSwitch)

        root.addView(button("Save and schedule") { save() })
        root.addView(button("Send a test reminder") { sendTest() })

        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun addField(parent: LinearLayout, label: String, value: Int): EditText {
        parent.addView(TextView(this).apply {
            text = label
            setPadding(0, dp(12), 0, 0)
        })
        val field = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(value.toString())
        }
        parent.addView(field)
        return field
    }

    private fun button(label: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            text = label
            isAllCaps = false
            setOnClickListener { onClick() }
        }
    }

    private fun save() {
        val start = startField.text.toString().toIntOrNull()
        val end = endField.text.toString().toIntOrNull()
        val target = targetField.text.toString().toIntOrNull()
        val glass = glassField.text.toString().toIntOrNull()

        if (start == null || end == null || target == null || glass == null ||
            start !in 0..23 || end !in 1..24 || end <= start ||
            glass !in 50..1000 || target !in 500..8000
        ) {
            toast("Check the numbers: start 0-23, end 1-24 and after start, glass 50-1000 ml, target 500-8000 ml.")
            return
        }

        prefs.startHour = start
        prefs.endHour = end
        prefs.targetMl = target
        prefs.glassMl = glass
        prefs.remindersOn = remindersSwitch.isChecked

        Reminders.scheduleNext(this)
        refresh()
        toast("Saved")
    }

    private fun sendTest() {
        if (!Reminders.canNotify(this)) {
            toast("Notifications are off for this app. Turn them on in your phone's app settings.")
            return
        }
        Reminders.showNotification(this)
    }

    private fun refresh() {
        progressText.text = "Today: " + prefs.drankToday() + " / " + prefs.targetMl + " ml"
        val slots = prefs.slotMinutes()
        summaryText.text = if (slots.isEmpty()) {
            "No reminders scheduled."
        } else {
            slots.size.toString() + " reminders, about every " + prefs.intervalMinutes +
                " min, from " + formatTime(slots.first()) + " to " + formatTime(slots.last()) + "."
        }
    }

    private fun formatTime(minutes: Int): String =
        String.format(Locale.US, "%02d:%02d", minutes / 60, minutes % 60)

    private fun askForNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
