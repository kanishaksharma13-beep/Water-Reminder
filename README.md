# Water Reminder

A tiny offline Android app that sends a "drink water" notification at even intervals through your day.

- No internet permission, no accounts, no analytics, no ads, no third-party libraries.
- Only two permissions: show notifications, and restart reminders after a phone reboot (granted silently at install).
- Settings and the daily count are stored privately on the phone. Backup is switched off.
- Defaults: 9:00 to midnight, 3000 ml target, 250 ml glass. That gives 12 reminders, about every 75 minutes, from 09:00 to 22:45.
- The "I drank 250 ml" button on each notification adds to the day's count.

## Get the APK (no Android Studio needed)

1. Create a **private** repository on GitHub and push this folder to it:

   ```
   cd WaterReminder
   git init -b main
   git add .
   git commit -m "Water reminder"
   git remote add origin https://github.com/<your-username>/<repo-name>.git
   git push -u origin main
   ```

2. Open the repository's **Actions** tab. The "Build APK" workflow starts on its own (or press "Run workflow").
3. When it finishes, open the run and download the **WaterReminder-apk** artifact (a zip containing `app-debug.apk`).
   The build also prints the APK's permission list and fails if INTERNET ever appears.
4. Copy `app-debug.apk` to your phone, open it, and allow installs from that source when asked.
   Play Protect may call it an unknown app because it is not from the Play Store. Choose "Install anyway".
5. Open the app once and allow notifications. Press "Send a test reminder" to check.

## Or build it in Android Studio

Open this folder in Android Studio and choose Build, then Build APK(s).

## Keeping reminders reliable

Reminders use inexact alarms, so they can arrive a few minutes late while the phone is idle.
Some phone makers (Xiaomi, Oppo, Vivo, Realme, OnePlus and others) stop background apps aggressively.
In the phone's Settings, open Apps, then Water Reminder, then Battery, and set it to Unrestricted
(or turn on Autostart if your phone has that option). This is a phone setting, not an app permission.

## Changing the schedule

Open the app, edit the start hour, end hour, daily target and glass size, then press "Save and schedule".
The app divides the active hours evenly by the number of glasses needed to reach the target.
