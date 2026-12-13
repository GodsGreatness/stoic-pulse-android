package com.stoicpulse.app.data.repository

import com.stoicpulse.app.data.local.AppDatabase
import com.stoicpulse.app.data.local.dao.UserDao
import com.stoicpulse.app.data.local.entity.UserEntity
import com.stoicpulse.app.data.preferences.SessionStore
import com.stoicpulse.app.domain.AuthValidator
import com.stoicpulse.app.security.PasswordHasher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

sealed interface AuthResult {
    data class Success(val user: UserEntity) : AuthResult
    data class Failure(val message: String) : AuthResult
}

interface AuthRepository {
    fun observeCurrentUser(): Flow<UserEntity?>
    suspend fun register(
        username: String,
        email: String,
        phone: String,
        password: String,
        confirmPassword: String,
    ): AuthResult

    suspend fun login(email: String, password: String): AuthResult
    suspend fun loginDemoAccount(): AuthResult
    fun logout()
}

class RoomAuthRepository(
    private val userDao: UserDao,
    private val sessionStore: SessionStore,
    private val ensureSeeded: (suspend () -> Unit)? = null,
) : AuthRepository {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeCurrentUser(): Flow<UserEntity?> {
        return sessionStore.currentUserId.flatMapLatest { id ->
            if (id == null) flowOf(null) else userDao.observeById(id)
        }
    }

    override suspend fun register(
        username: String,
        email: String,
        phone: String,
        password: String,
        confirmPassword: String,
    ): AuthResult {
        when (val check = AuthValidator.validateRegistration(username, email, phone, password, confirmPassword)) {
            is AuthValidator.ValidationResult.Invalid -> return AuthResult.Failure(check.message)
            AuthValidator.ValidationResult.Valid -> Unit
        }

        val normalizedEmail = email.trim().lowercase()
        if (userDao.findByEmail(normalizedEmail) != null) {
            return AuthResult.Failure("An account with this email already exists")
        }

        val hashed = PasswordHasher.hashPassword(password)
        val newUser = UserEntity(
            username = username.trim(),
            email = normalizedEmail,
            phone = phone.trim(),
            passwordHash = hashed.hash,
            passwordSalt = hashed.salt,
        )
        val insertedId = userDao.insert(newUser)
        val persisted = newUser.copy(id = insertedId)
        sessionStore.setCurrentUserId(insertedId)
        return AuthResult.Success(persisted)
    }

    override suspend fun login(email: String, password: String): AuthResult {
        when (val check = AuthValidator.validateLogin(email, password)) {
            is AuthValidator.ValidationResult.Invalid -> return AuthResult.Failure(check.message)
            AuthValidator.ValidationResult.Valid -> Unit
        }

        ensureSeeded?.invoke()
        val normalizedEmail = email.trim().lowercase()
        val user = userDao.findByEmail(normalizedEmail)
            ?: return AuthResult.Failure("Invalid email or password")

        if (!PasswordHasher.verifyPassword(password, user.passwordHash, user.passwordSalt)) {
            return AuthResult.Failure("Invalid email or password")
        }

        sessionStore.setCurrentUserId(user.id)
        return AuthResult.Success(user)
    }

    override suspend fun loginDemoAccount(): AuthResult {
        ensureSeeded?.invoke()
        return login(AppDatabase.DEMO_EMAIL, AppDatabase.DEMO_PASSWORD)
    }

    override fun logout() {
        sessionStore.setCurrentUserId(null)
    }
}
