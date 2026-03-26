package com.example.bizimzikirmatik.domain.repository

import com.example.bizimzikirmatik.data.model.User
import com.example.bizimzikirmatik.data.model.UserZikirProgress
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentUser: User?
    fun loginWithGoogle(idToken: String): Flow<Result<User>>
    fun loginWithEmail(email: String, password: String): Flow<Result<User>>
    fun registerWithEmail(email: String, password: String, name: String): Flow<Result<User>>
    fun logout()
    fun isUserLoggedIn(): Boolean
    fun getAllUsers(): Flow<List<User>>
    fun getUserById(userId: String): Flow<User?>
    suspend fun updateUserData(user: User): Result<Unit>
    suspend fun updateZikirProgress(userId: String, progress: List<UserZikirProgress>): Result<Unit>
}
