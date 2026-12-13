package com.stoicpulse.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.stoicpulse.app.data.local.entity.UserEntity
import com.stoicpulse.app.data.preferences.SessionStore
import com.stoicpulse.app.data.repository.AuthRepository
import com.stoicpulse.app.data.repository.QuoteRepository
import com.stoicpulse.app.worker.ReminderScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class ProfileUiState(
    val user: UserEntity? = null,
    val favoriteCount: Int = 0,
    val noteCount: Int = 0,
    val customQuoteCount: Int = 0,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 8,
)

class ProfileViewModel(
    private val userId: Long,
    private val authRepository: AuthRepository,
    quoteRepository: QuoteRepository,
    private val sessionStore: SessionStore,
    private val reminderScheduler: ReminderScheduler,
) : ViewModel() {

    val uiState: StateFlow<ProfileUiState> = combine(
        authRepository.observeCurrentUser(),
        quoteRepository.observeFavoriteCount(userId),
        quoteRepository.observeNoteCount(userId),
        quoteRepository.observeCustomQuoteCount(userId),
        sessionStore.dailyReminderEnabled,
        sessionStore.reminderHour,
    ) { values ->
        ProfileUiState(
            user = values[0] as UserEntity?,
            favoriteCount = values[1] as Int,
            noteCount = values[2] as Int,
            customQuoteCount = values[3] as Int,
            reminderEnabled = values[4] as Boolean,
            reminderHour = values[5] as Int,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProfileUiState(),
    )

    fun setReminderEnabled(enabled: Boolean) {
        sessionStore.setDailyReminderEnabled(enabled)
        if (enabled) {
            reminderScheduler.scheduleDailyReminder(sessionStore.reminderHour.value)
        } else {
            reminderScheduler.cancelDailyReminder()
        }
    }

    fun setReminderHour(hour: Int) {
        val clamped = hour.coerceIn(0, 23)
        sessionStore.setReminderHour(clamped)
        if (sessionStore.dailyReminderEnabled.value) {
            reminderScheduler.scheduleDailyReminder(clamped)
        }
    }

    fun sendTestNotification() {
        reminderScheduler.triggerInstantPreviewNotification()
    }

    fun signOut() {
        authRepository.logout()
    }

    class Factory(
        private val userId: Long,
        private val authRepository: AuthRepository,
        private val quoteRepository: QuoteRepository,
        private val sessionStore: SessionStore,
        private val reminderScheduler: ReminderScheduler,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ProfileViewModel(
                userId = userId,
                authRepository = authRepository,
                quoteRepository = quoteRepository,
                sessionStore = sessionStore,
                reminderScheduler = reminderScheduler,
            ) as T
        }
    }
}
