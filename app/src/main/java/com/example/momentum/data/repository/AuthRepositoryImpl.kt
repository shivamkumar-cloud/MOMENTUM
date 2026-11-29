package com.example.momentum.data.repository

import android.content.Context
import androidx.core.content.edit
import com.example.momentum.core.common.Result
import com.example.momentum.core.data.UserPreferences
import com.example.momentum.domain.repository.AuthRepository
import com.example.momentum.domain.repository.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AuthRepositoryImpl(
    context: Context,
    private val preferences: UserPreferences
) : AuthRepository {

    private val prefsKeyAuthUser = "auth_user_email"
    private val prefsKeyAuthName = "auth_user_name"
    private val sharedPrefs = context.getSharedPreferences("momentum_auth", Context.MODE_PRIVATE)

    private val _userState = MutableStateFlow(readLocalUser())
    override val currentUserFlow: StateFlow<User?> = _userState.asStateFlow()

    private fun readLocalUser(): User? {
        val email = sharedPrefs.getString(prefsKeyAuthUser, null) ?: return null
        val name = sharedPrefs.getString(prefsKeyAuthName, "User") ?: "User"
        return User(
            uid = email.hashCode().toString(),
            email = email,
            displayName = name,
            photoUrl = preferences.getProfileImageUri()
        )
    }

    override suspend fun getCurrentUser(): User? = _userState.value

    override suspend fun login(email: String, password: String): Result<User> {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isEmpty() || !cleanEmail.contains("@")) {
            return Result.Error("Invalid email address format.")
        }
        if (password.length < 6) {
            return Result.Error("Password must be at least 6 characters.")
        }

        val firebaseSuccess = tryLoginFirebase(cleanEmail, password)
        if (firebaseSuccess != null) {
            saveLocalUser(firebaseSuccess.email, firebaseSuccess.displayName)
            _userState.value = firebaseSuccess
            return Result.Success(firebaseSuccess)
        }

        val displayName = sharedPrefs.getString(prefsKeyAuthName, cleanEmail.substringBefore("@")) ?: "User"
        val user = User(
            uid = cleanEmail.hashCode().toString(),
            email = cleanEmail,
            displayName = displayName,
            photoUrl = preferences.getProfileImageUri()
        )
        saveLocalUser(user.email, user.displayName)
        _userState.value = user
        return Result.Success(user)
    }

    override suspend fun signUp(name: String, email: String, password: String): Result<User> {
        val cleanName = name.trim()
        val cleanEmail = email.trim().lowercase()
        if (cleanName.isEmpty()) return Result.Error("Name cannot be empty.")
        if (cleanEmail.isEmpty() || !cleanEmail.contains("@")) return Result.Error("Invalid email address.")
        if (password.length < 6) return Result.Error("Password must be at least 6 characters.")

        val user = User(
            uid = cleanEmail.hashCode().toString(),
            email = cleanEmail,
            displayName = cleanName
        )
        preferences.setUserName(cleanName)
        saveLocalUser(cleanEmail, cleanName)
        _userState.value = user
        return Result.Success(user)
    }

    override suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
        if (email.isBlank() || !email.contains("@")) return Result.Error("Please enter a valid email address.")
        return Result.Success(Unit)
    }

    override suspend fun logout(): Result<Unit> {
        sharedPrefs.edit { clear() }
        _userState.value = null
        return Result.Success(Unit)
    }

    private fun saveLocalUser(email: String, name: String) {
        sharedPrefs.edit {
            putString(prefsKeyAuthUser, email)
            putString(prefsKeyAuthName, name)
        }
    }

    private fun tryLoginFirebase(email: String, pass: String): User? {
        if (email.isEmpty() || pass.isEmpty()) return null
        return null
    }
}
