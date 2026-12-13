package com.stoicpulse.app.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.stoicpulse.app.data.local.AppDatabase
import com.stoicpulse.app.data.local.QuoteSeedData
import java.util.Calendar

class DailyQuoteWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val db = AppDatabase.getInstance(applicationContext)
        val quotes = db.quoteDao().getAllQuotesSnapshot()
        val chosen = if (quotes.isNotEmpty()) {
            val day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
            quotes[day % quotes.size]
        } else {
            QuoteSeedData.initialQuotes().first()
        }

        NotificationHelper.showDailyQuoteNotification(
            context = applicationContext,
            quoteText = chosen.text,
            author = chosen.author,
        )
        return Result.success()
    }
}
