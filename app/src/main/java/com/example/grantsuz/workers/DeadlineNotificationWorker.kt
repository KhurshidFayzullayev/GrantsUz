package com.example.grantsuz.workers

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.example.grantsuz.data.repository.GrantRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

@HiltWorker
class DeadlineNotificationWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val grantRepository: GrantRepository
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val grantsResult = grantRepository.getGrants().first()
            grantsResult.onSuccess { grants ->
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val today = Calendar.getInstance()

                grants.forEach { grant ->
                    try {
                        val deadline = sdf.parse(grant.deadline) ?: return@forEach
                        val deadlineCal = Calendar.getInstance().apply { time = deadline }
                        val daysLeft = TimeUnit.MILLISECONDS.toDays(
                            deadlineCal.timeInMillis - today.timeInMillis
                        ).toInt()

                        if (daysLeft in 1..7) {
                            showDeadlineNotification(grant.title, daysLeft)
                        }
                    } catch (_: Exception) {}
                }
            }
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    private fun showDeadlineNotification(grantTitle: String, daysLeft: Int) {
        val channelId = "grantyuz_deadlines"
        val manager = applicationContext
            .getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId, "Deadline Alerts",
                NotificationManager.IMPORTANCE_HIGH
            )
            manager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setContentTitle("⏰ Deadline approaching!")
            .setContentText("$grantTitle — only $daysLeft day${if (daysLeft > 1) "s" else ""} left")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        manager.notify(grantTitle.hashCode(), notification)
    }
}