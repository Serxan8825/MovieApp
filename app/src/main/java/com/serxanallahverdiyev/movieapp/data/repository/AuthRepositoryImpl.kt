package com.serxanallahverdiyev.movieapp.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.serxanallahverdiyev.movieapp.domain.model.User
import com.serxanallahverdiyev.movieapp.domain.repository.AuthRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : AuthRepository {

    override val currentUser: Flow<User?> = callbackFlow {
        val authStateListener = FirebaseAuth.AuthStateListener { auth ->
            val firebaseUser = auth.currentUser
            if (firebaseUser == null) {
                trySend(null)
            } else {
                trySend(User(
                    uid = firebaseUser.uid,
                    displayName = firebaseUser.displayName ?: "",
                    email = firebaseUser.email ?: ""
                ))
            }
        }
        firebaseAuth.addAuthStateListener(authStateListener)
        awaitClose { firebaseAuth.removeAuthStateListener(authStateListener) }
    }

    override suspend fun signInWithGoogle(idToken: String): Result<User> = runCatching {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        val authResult = firebaseAuth.signInWithCredential(credential).await()
        val firebaseUser = authResult.user ?: throw Exception("Firebase Authentication uğursuz oldu: İstifadəçi tapılmadı.")
        
        val user = User(
            uid = firebaseUser.uid,
            displayName = firebaseUser.displayName ?: "User",
            email = firebaseUser.email ?: "",
            avatarId = "avatar_01",
            createdAt = System.currentTimeMillis()
        )

        try {
            val userRef = firestore.collection("users").document(user.uid)
            val doc = userRef.get().await()
            if (!doc.exists()) {
                userRef.set(UserDto.fromUser(user)).await()
            }
        } catch (e: Exception) {
            // Firestore write failure handled by returning the user object
        }
        
        user
    }

    override suspend fun signOut() {
        firebaseAuth.signOut()
    }

    override suspend fun getProfile(uid: String): Result<User?> = runCatching {
        val doc = firestore.collection("users").document(uid).get().await()
        doc.toObject(UserDto::class.java)?.toUser()
    }

    override fun observeProfile(uid: String): Flow<User?> = callbackFlow {
        val subscription = firestore.collection("users").document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val user = snapshot?.toObject(UserDto::class.java)?.toUser()
                trySend(user)
            }
        awaitClose { subscription.remove() }
    }

    override suspend fun saveProfile(user: User): Result<Unit> = runCatching {
        firestore.collection("users").document(user.uid).set(UserDto.fromUser(user)).await()
    }
}

data class UserDto(
    val uid: String = "",
    val displayName: String = "",
    val email: String = "",
    val avatarId: String = "avatar_01",
    val createdAt: Long = 0
) {
    fun toUser() = User(uid, displayName, email, avatarId, createdAt)
    companion object {
        fun fromUser(user: User) = UserDto(user.uid, user.displayName, user.email, user.avatarId, user.createdAt)
    }
}
