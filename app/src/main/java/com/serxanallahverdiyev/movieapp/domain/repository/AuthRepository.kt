package com.serxanallahverdiyev.movieapp.domain.repository

import com.serxanallahverdiyev.movieapp.domain.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentUser: Flow<User?>
    suspend fun signInWithGoogle(idToken: String): Result<User>
    suspend fun signOut()
    suspend fun getProfile(uid: String): Result<User?>
    fun observeProfile(uid: String): Flow<User?>
    suspend fun saveProfile(user: User): Result<Unit>
}
