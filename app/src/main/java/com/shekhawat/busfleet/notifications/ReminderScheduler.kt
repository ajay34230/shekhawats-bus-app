package com.shekhawat.busfleet.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.shekhawat.busfleet.MainActivity
import com.shekhawat.busfleet.R
import com.shekhawat.busfleet.data.BusFleetDatabase
import com.shekhawat.busfleet.domain.LocalEntry
import com.shekhawat.busfleet.domain.ReminderTime
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

object ReminderScheduler {
    private const val WORK_PREFIX = "busfleet-reminder-"

    fun schedule(context: Context, entry: LocalEntry) {
        if (entry.moduleKey != "reminders" || entry.fields["status"] == "Done") {
            cancel(context, entry.id)
            return
        }
        val occurrence = scheduledOccurrence(entry) ?: run {
            cancel(context, entry.id)
            return
        }
        val delay = Duration.between(LocalDateTime.now(), occurrence).toMillis().coerceAtLeast(0L)
        NotificationManagerCompat.from(context.applicationContext).cancel(entry.id.hashCode())
        val request = OneTimeWorkRequestBuilder<ReminderNotificationWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(ReminderNotificationWorker.KEY_ID to entry.id, ReminderNotificationWorker.KEY_OCCURRENCE to occurrence.toString()))
            .build()
        WorkManager.getInstance(context.applicationContext)
            .enqueueUniqueWork(WORK_PREFIX + entry.id, ExistingWorkPolicy.REPLACE, request)
    }

    fun cancel(context: Context, id: String) {
        WorkManager.getInstance(context.applicationContext).cancelUniqueWork(WORK_PREFIX + id)
        NotificationManagerCompat.from(context.applicationContext).cancel(id.hashCode())
    }

    private fun scheduledOccurrence(entry: LocalEntry): LocalDateTime? =
        ReminderTime.occurrence(entry.fields["date"].orEmpty(), entry.fields["notifyTime"].orEmpty())
}

class ReminderNotificationWorker(context: Context, parameters: WorkerParameters) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result {
        val reminderId = inputData.getString(KEY_ID) ?: return Result.failure()
        val expectedOccurrence = inputData.getString(KEY_OCCURRENCE) ?: return Result.failure()
        val entity = BusFleetDatabase.get(applicationContext).entryDao().findById(reminderId) ?: return Result.success()
        val entry = entity.toDomain()
        if (entry.moduleKey != "reminders" || entry.fields["status"] == "Done") return Result.success()
        val actualOccurrence = ReminderTime.occurrence(entry.fields["date"].orEmpty(), entry.fields["notifyTime"].orEmpty())?.toString()
            ?: return Result.success()
        if (actualOccurrence != expectedOccurrence) return Result.success()
        if (LocalDateTime.parse(actualOccurrence).isAfter(LocalDateTime.now())) return Result.retry()
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(applicationContext, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return Result.success()
        }
        postPrivateNotification(reminderId)
        return Result.success()
    }

    private fun postPrivateNotification(reminderId: String) {
        val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "BusFleet reminders", NotificationManager.IMPORTANCE_DEFAULT),
            )
        }
        val openApp = android.app.PendingIntent.getActivity(
            applicationContext,
            reminderId.hashCode(),
            android.content.Intent(applicationContext, MainActivity::class.java)
                .putExtra(MainActivity.EXTRA_OPEN_SCREEN, MainActivity.SCREEN_REMINDERS)
                .addFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP or android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP),
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(applicationContext.getString(R.string.app_name))
            .setContentText(if (applicationContext.getSharedPreferences("busfleet_local_v1", Context.MODE_PRIVATE).getString("ui_language", "en") == "hi") {
                "याद दिलाने का समय हुआ है। ऐप खोलें।"
            } else {
                "A reminder is due. Open the app."
            })
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        runCatching { NotificationManagerCompat.from(applicationContext).notify(reminderId.hashCode(), notification) }
    }

    companion object {
        const val KEY_ID = "reminder_id"
        const val KEY_OCCURRENCE = "reminder_occurrence"
        private const val CHANNEL_ID = "busfleet_reminders"
    }
}
