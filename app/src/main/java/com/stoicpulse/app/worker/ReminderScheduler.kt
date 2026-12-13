package com.stoicpulse.app.worker

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.Calendar
import java.util.concurrent.TimeUnit

interface ReminderScheduler {
    fun scheduleDailyReminder(hourOfDay: Int)
    fun cancelDailyReminder()
    fun triggerInstantPreviewNotification()
}

class WorkManagerReminderScheduler(
    private val context: Context,
) : ReminderScheduler {

    private val workManager: WorkManager by lazy { WorkManager.getInstance(context.applicationContext) }

    override fun scheduleDailyReminder(hourOfDay: Int) {
        val initialDelayMs = computeInitialDelayMillis(hourOfDay)
        val request = PeriodicWorkRequestBuilder<DailyQuoteWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(initialDelayMs, TimeUnit.MILLISECONDS)
            .build()

        workManager.enqueueUniquePeriodicWork(
            UNIQUE_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request,
        )
    }

    override fun cancelDailyReminder() {
        workManager.cancelUniqueWork(UNIQUE_WORK_NAME)
    }

    override fun triggerInstantPreviewNotification() {
        val request = OneTimeWorkRequestBuilder<DailyQuoteWorker>().build()
        workManager.enqueue(request)
    }

    companion object {
        const val UNIQUE_WORK_NAME = "stoic_pulse_daily_quote"

        fun computeInitialDelayMillis(hourOfDay: Int, nowMillis: Long = System.currentTimeMillis()): Long {
            val targetHour = hourOfDay.coerceIn(0, 23)
            val cal = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                set(Calendar.HOUR_OF_DAY, targetHour)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            if (cal.timeInMillis <= nowMillis) {
                cal.add(Calendar.DAY_OF_MONTH, 1)
            }
            return cal.timeInMillis - nowMillis
        }
    }
}
