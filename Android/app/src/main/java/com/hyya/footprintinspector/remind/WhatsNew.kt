// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

package com.hyya.footprintinspector.remind

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.hyya.footprintinspector.BuildConfig
import com.hyya.footprintinspector.MainActivity
import com.hyya.footprintinspector.R
import java.io.File

/**
 * What a new version adds (R4, owner 9 Dec): shown once, on the first launch after an update, to people who
 * have used the app before; always in Settings. And R5: an opt-in notification when an update that adds
 * checks is installed (Android only). All on this device: nothing is fetched or sent.
 */
object WhatsNew {
    /** Per version, in plain words. A version with no entry shows nothing and sends nothing. */
    val notes: Map<String, List<String>> = mapOf(
        "1.1.6" to listOf(
            "Sensitive apps can now look inside an app it finds and name the ad and analytics companies whose code is built into it.",
            "For each company, it shows what that company says its code collects.",
            "Tracker now answers \"What did they send?\" and shows where each app says what it shares.",
        ),
        "1.1.5" to listOf(
            "Sensitive apps now gives advice checked for each app it finds, including access it doesn't need and your precise location.",
            "Footprint now shows that apps can read your ringtone and alarm names.",
            "The VPN line now says what apps can't see, like VPNs built into a browser.",
            "This app now asks only for your rough area, never your exact spot.",
            "Clearer pages: one main button, a way back to your score, and what changed since your last check.",
        ),
    )
    /** The notification's one line, per version. */
    private val headline: Map<String, String> = mapOf(
        "1.1.6" to "Sensitive apps can now look inside an app for ad and analytics code. Check again to see it.",
        "1.1.5" to "Sensitive apps now also checks for precise location. Check again to see what's changed.",
    )

    private const val SEEN = "whatsNew.seen"
    const val NOTIFY = "whatsNew.notify"
    private const val CHANNEL = "new-checks"

    val version: String get() = BuildConfig.VERSION_NAME.substringBefore("-")
    val current: List<String>? get() = notes[version]

    /** Someone who has checked before: a saved check history (Clear history removes it). */
    fun usedBefore(c: Context) = File(c.noBackupFilesDir, "scan-history.json").isFile

    /** True once per version, and never on a fresh install (there's nothing "new" to someone new). */
    fun shouldShow(c: Context): Boolean {
        val prefs = c.getSharedPreferences("app", Context.MODE_PRIVATE)
        if (prefs.getString(SEEN, null) == version) return false
        if (current == null || !usedBefore(c)) { markSeen(c); return false }
        return true
    }

    fun markSeen(c: Context) = c.getSharedPreferences("app", Context.MODE_PRIVATE).edit().putString(SEEN, version).apply()

    fun notifyOn(c: Context) = c.getSharedPreferences("app", Context.MODE_PRIVATE).getBoolean(NOTIFY, false)
    fun setNotify(c: Context, on: Boolean) = c.getSharedPreferences("app", Context.MODE_PRIVATE).edit().putBoolean(NOTIFY, on).apply()

    /** R5: only if turned on, only for someone who has checked before, only when this version adds something. */
    @android.annotation.SuppressLint("MissingPermission") // checked below with canNotify()
    fun postIfDue(c: Context) {
        if (!notifyOn(c) || !usedBefore(c)) return
        val line = headline[version] ?: return
        if (!NotificationManagerCompat.from(c).areNotificationsEnabled() || !ScanReminder.canNotify(c)) return
        val nm = c.getSystemService(NotificationManager::class.java)
        // Its own quiet channel, so people can turn it off apart from the check reminder.
        nm.createNotificationChannel(NotificationChannel(CHANNEL, "New checks after an update", NotificationManager.IMPORTANCE_LOW))
        val open = PendingIntent.getActivity(c, 2,
            Intent(c, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val n = NotificationCompat.Builder(c, CHANNEL)
            .setSmallIcon(R.drawable.ic_notification)
            .setLargeIcon(android.graphics.BitmapFactory.decodeResource(c.resources, R.drawable.mascot_cutout))
            .setContentTitle("New checks in this update").setContentText(line)
            .setStyle(NotificationCompat.BigTextStyle().bigText(line))
            .setContentIntent(open).setAutoCancel(true).build()
        runCatching { NotificationManagerCompat.from(c).notify(2, n) }
    }
}

/** Sent by Android to this app only, right after it's updated. Not delivered if the app was never opened or was force-stopped. */
class UpdateReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) WhatsNew.postIfDue(context)
    }
}
