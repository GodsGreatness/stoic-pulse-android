package com.stoicpulse.app.data.preferences

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface SessionStore {
    val currentUserId: StateFlow<Long?>
    val dailyReminderEnabled: StateFlow<Boolean>
    val reminderHour: StateFlow<Int>

    fun setCurrentUserId(userId: Long?)
    fun setDailyReminderEnabled(enabled: Boolean)
    fun setReminderHour(hourOfDay: Int)
}

class SharedPreferencesSessionStore(context: Context) : SessionStore {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _currentUserId = MutableStateFlow(readUserId())
    override val currentUserId: StateFlow<Long?> = _currentUserId.asStateFlow()

    private val _dailyReminderEnabled =
        MutableStateFlow(prefs.getBoolean(KEY_REMINDER_ENABLED, false))
    override val dailyReminderEnabled: StateFlow<Boolean> = _dailyReminderEnabled.asStateFlow()

    private val _reminderHour =
        MutableStateFlow(prefs.getInt(KEY_REMINDER_HOUR, DEFAULT_REMINDER_HOUR))
    override val reminderHour: StateFlow<Int> = _reminderHour.asStateFlow()

    override fun setCurrentUserId(userId: Long?) {
        if (userId == null) {
            prefs.edit().remove(KEY_USER_ID).apply()
        } else {
            prefs.edit().putLong(KEY_USER_ID, userId).apply()
        }
        _currentUserId.value = userId
    }

    override fun setDailyReminderEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_REMINDER_ENABLED, enabled).apply()
        _dailyReminderEnabled.value = enabled
    }

    override fun setReminderHour(hourOfDay: Int) {
        val clamped = hourOfDay.coerceIn(0, 23)
        prefs.edit().putInt(KEY_REMINDER_HOUR, clamped).apply()
        _reminderHour.value = clamped
    }

    private fun readUserId(): Long? {
        return if (prefs.contains(KEY_USER_ID)) {
            prefs.getLong(KEY_USER_ID, -1L).takeIf { it > 0L }
        } else {
            null
        }
    }

    companion object {
        private const val PREFS_NAME = "stoic_pulse_session"
        private const val KEY_USER_ID = "current_user_id"
        private const val KEY_REMINDER_ENABLED = "daily_reminder_enabled"
        private const val KEY_REMINDER_HOUR = "reminder_hour"
        const val DEFAULT_REMINDER_HOUR = 8
    }
}
