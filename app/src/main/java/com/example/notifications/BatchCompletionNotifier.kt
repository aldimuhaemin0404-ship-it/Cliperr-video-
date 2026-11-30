package com.example.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.domain.model.BatchQueueItem

object BatchCompletionNotifier {

    const val CHANNEL_ID = "cloud_batch_completion"
    const val EXTRA_OPEN_BATCH_QUEUE = "extra_open_batch_queue"
    const val EXTRA_BATCH_JOB_ID = "extra_batch_job_id"
    private const val SUMMARY_NOTIFICATION_ID = 90210

    fun requiresRuntimePermission(): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    fun isPermissionGranted(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        val existing = manager.getNotificationChannel(CHANNEL_ID)
        if (existing != null) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notification_channel_cloud_batch_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.notification_channel_cloud_batch_desc)
            enableVibration(true)
        }
        manager.createNotificationChannel(channel)
    }

    @SuppressLint("MissingPermission")
    fun notifyJobCompleted(context: Context, job: BatchQueueItem): Boolean {
        if (!isPermissionGranted(context)) return false
        ensureChannel(context)

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_BATCH_QUEUE, true)
            putExtra(EXTRA_BATCH_JOB_ID, job.id)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            job.id.hashCode(),
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val clipsLabel = if (job.generatedClipsCount > 0) {
            "${job.generatedClipsCount} klip AI siap"
        } else {
            "Analisis AI selesai"
        }
        val gallerySuffix = if (job.exportedClipId != null) " • Klip #1 tersimpan di Galeri HP" else ""
        val bodyText = "$clipsLabel$gallerySuffix"

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_cloud_batch_notify)
            .setContentTitle("Cloud AI Selesai: ${job.sourceLabel.take(36)}")
            .setContentText(bodyText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bodyText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        return runCatching {
            NotificationManagerCompat.from(context).notify(job.id.hashCode(), notification)
            true
        }.getOrDefault(false)
    }

    @SuppressLint("MissingPermission")
    fun notifyBatchRunFinished(context: Context, completedCount: Int): Boolean {
        if (completedCount <= 0 || !isPermissionGranted(context)) return false
        ensureChannel(context)

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_BATCH_QUEUE, true)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            SUMMARY_NOTIFICATION_ID,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val bodyText = "$completedCount video selesai dianalisis di Cloud AI dan siap dibuka di aplikasi."
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_cloud_batch_notify)
            .setContentTitle("Antrean Batch Cloud Selesai")
            .setContentText(bodyText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bodyText))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        return runCatching {
            NotificationManagerCompat.from(context).notify(SUMMARY_NOTIFICATION_ID, notification)
            true
        }.getOrDefault(false)
    }
}
