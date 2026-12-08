package com.shekhawat.busfleet

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.shekhawat.busfleet.data.BusFleetRepository

internal object ReminderScheduler {
    private const val CHANNEL_ID = "busfleet_reminders"
    fun schedule(context: Context, id: Long, title: String, dueAt: Long) {
        createChannel(context)
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = "com.shekhawat.busfleet.REMINDER"
            putExtra("reminder_id", id)
            putExtra("reminder_title", title)
        }
        val pending = PendingIntent.getBroadcast(context, id.toInt(), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, dueAt, pending)
    }

    fun cancel(context: Context, id: Long) {
        val intent = Intent(context, ReminderReceiver::class.java).apply { action = "com.shekhawat.busfleet.REMINDER" }
        val pending = PendingIntent.getBroadcast(context, id.toInt(), intent, PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE) ?: return
        (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pending)
        pending.cancel()
    }

    private fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(NotificationChannel(CHANNEL_ID, "BusFleet reminders", NotificationManager.IMPORTANCE_DEFAULT))
        }
    }

    const val CHANNEL = CHANNEL_ID
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != "com.shekhawat.busfleet.REMINDER") return
        val id = intent.getLongExtra("reminder_id", 0L)
        val title = intent.getStringExtra("reminder_title") ?: "BusFleet reminder due"
        val openApp = PendingIntent.getActivity(context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val notification = NotificationCompat.Builder(context, ReminderScheduler.CHANNEL)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText("Open BusFleet Pro to review this reminder.")
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .build()
        runCatching {
            (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).notify(id.toInt(), notification)
        }
    }
}

class ReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pending = goAsync()
        Thread {
            val repository = BusFleetRepository(context.applicationContext)
            try {
                repository.reminders().forEach { ReminderScheduler.schedule(context, it.id, it.title, it.dueAt) }
            } catch (_: Exception) {
                // Keep boot processing bounded; the saved reminder records remain available in-app.
            } finally {
                repository.close()
                pending.finish()
            }
        }.start()
    }
}
