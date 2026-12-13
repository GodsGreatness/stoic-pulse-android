package com.stoicpulse.app.di

import android.content.Context
import com.stoicpulse.app.data.local.AppDatabase
import com.stoicpulse.app.data.preferences.SessionStore
import com.stoicpulse.app.data.preferences.SharedPreferencesSessionStore
import com.stoicpulse.app.data.repository.AuthRepository
import com.stoicpulse.app.data.repository.QuoteRepository
import com.stoicpulse.app.data.repository.RoomAuthRepository
import com.stoicpulse.app.data.repository.RoomQuoteRepository
import com.stoicpulse.app.worker.ReminderScheduler
import com.stoicpulse.app.worker.WorkManagerReminderScheduler

class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    val database: AppDatabase by lazy {
        AppDatabase.getInstance(appContext)
    }

    val sessionStore: SessionStore by lazy {
        SharedPreferencesSessionStore(appContext)
    }

    val authRepository: AuthRepository by lazy {
        RoomAuthRepository(
            userDao = database.userDao(),
            sessionStore = sessionStore,
            ensureSeeded = { AppDatabase.seedInitialData(database) },
        )
    }

    val quoteRepository: QuoteRepository by lazy {
        RoomQuoteRepository(quoteDao = database.quoteDao())
    }

    val reminderScheduler: ReminderScheduler by lazy {
        WorkManagerReminderScheduler(appContext)
    }
}
