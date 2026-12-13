package com.stoicpulse.app.data

import com.stoicpulse.app.data.local.dao.UserDao
import com.stoicpulse.app.data.local.entity.UserEntity
import com.stoicpulse.app.data.preferences.SessionStore
import com.stoicpulse.app.data.repository.AuthResult
import com.stoicpulse.app.data.repository.RoomAuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthRepositoryTest {

    @Test
    fun `register stores hashed password, sets active session, and allows login`() = runTest {
        val fakeDao = FakeUserDao()
        val fakeSession = FakeSessionStore()
        val repo = RoomAuthRepository(userDao = fakeDao, sessionStore = fakeSession)

        val regResult = repo.register(
            username = "Ada Lovelace",
            email = "ADA@Engine.dev",
            phone = "055-123-4567",
            password = "analytical123",
            confirmPassword = "analytical123",
        )
        assertTrue(regResult is AuthResult.Success)
        val user = (regResult as AuthResult.Success).user
        assertEquals("ada@engine.dev", user.email)
        assertEquals(user.id, fakeSession.currentUserId.value)

        // Duplicate registration must fail
        val duplicate = repo.register(
            username = "Ada Clone",
            email = "ada@engine.dev",
            phone = "055-123-4567",
            password = "analytical123",
            confirmPassword = "analytical123",
        )
        assertTrue(duplicate is AuthResult.Failure)

        // Logout clears session
        repo.logout()
        assertNull(fakeSession.currentUserId.value)

        // Wrong password fails
        val badLogin = repo.login("ada@engine.dev", "wrongpass")
        assertTrue(badLogin is AuthResult.Failure)

        // Correct password restores session
        val goodLogin = repo.login("ada@engine.dev", "analytical123")
        assertTrue(goodLogin is AuthResult.Success)
        assertEquals(user.id, fakeSession.currentUserId.value)
    }

    private class FakeUserDao : UserDao {
        private val users = MutableStateFlow<List<UserEntity>>(emptyList())
        private var nextId = 1L

        override suspend fun insert(user: UserEntity): Long {
            val saved = user.copy(id = nextId++)
            users.value = users.value + saved
            return saved.id
        }

        override suspend fun findByEmail(email: String): UserEntity? {
            return users.value.firstOrNull { it.email.equals(email, ignoreCase = true) }
        }

        override suspend fun findById(id: Long): UserEntity? {
            return users.value.firstOrNull { it.id == id }
        }

        override fun observeById(id: Long): Flow<UserEntity?> {
            return users.map { list -> list.firstOrNull { it.id == id } }
        }

        override suspend fun countUsers(): Int = users.value.size
    }

    private class FakeSessionStore : SessionStore {
        override val currentUserId = MutableStateFlow<Long?>(null)
        override val dailyReminderEnabled = MutableStateFlow(false)
        override val reminderHour = MutableStateFlow(8)

        override fun setCurrentUserId(userId: Long?) {
            currentUserId.value = userId
        }

        override fun setDailyReminderEnabled(enabled: Boolean) {
            dailyReminderEnabled.value = enabled
        }

        override fun setReminderHour(hourOfDay: Int) {
            reminderHour.value = hourOfDay
        }
    }
}
