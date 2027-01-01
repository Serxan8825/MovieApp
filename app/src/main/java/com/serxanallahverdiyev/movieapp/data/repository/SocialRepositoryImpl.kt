package com.serxanallahverdiyev.movieapp.data.repository

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.serxanallahverdiyev.movieapp.domain.repository.Comment
import com.serxanallahverdiyev.movieapp.domain.repository.SocialRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SocialRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : SocialRepository {

    override suspend fun toggleLike(userId: String, mediaId: String, mediaType: String, tmdbId: Int): Result<Unit> = runCatching {
        val mediaRef = firestore.collection("media").document(mediaId)
        val likeRef = mediaRef.collection("likes").document(userId)
        val userLikeRef = firestore.collection("users").document(userId).collection("likes").document(mediaId)

        firestore.runTransaction { transaction ->
            val likeDoc = transaction.get(likeRef)
            if (likeDoc.exists()) {
                transaction.delete(likeRef)
                transaction.delete(userLikeRef)
                transaction.update(mediaRef, "likeCount", FieldValue.increment(-1))
            } else {
                transaction.set(mediaRef, mapOf(
                    "mediaType" to mediaType,
                    "tmdbId" to tmdbId,
                    "likeCount" to FieldValue.increment(1)
                ), com.google.firebase.firestore.SetOptions.merge())
                transaction.set(likeRef, mapOf(
                    "userId" to userId,
                    "createdAt" to FieldValue.serverTimestamp()
                ))
                transaction.set(userLikeRef, mapOf(
                    "mediaType" to mediaType,
                    "tmdbId" to tmdbId,
                    "createdAt" to FieldValue.serverTimestamp()
                ))
            }
        }.await()
    }

    override fun isLiked(userId: String, mediaId: String): Flow<Boolean> = callbackFlow {
        val subscription = firestore.collection("media").document(mediaId)
            .collection("likes").document(userId)
            .addSnapshotListener { snapshot, _ ->
                trySend(snapshot?.exists() ?: false)
            }
        awaitClose { subscription.remove() }
    }

    override fun getLikeCount(mediaId: String): Flow<Int> = callbackFlow {
        val subscription = firestore.collection("media").document(mediaId)
            .addSnapshotListener { snapshot, _ ->
                val count = snapshot?.getLong("likeCount")?.toInt() ?: 0
                trySend(if (count < 0) 0 else count)
            }
        awaitClose { subscription.remove() }
    }

    override fun getLikedMediaIds(userId: String): Flow<List<Pair<String, Int>>> = callbackFlow {
        val subscription = firestore.collection("users").document(userId)
            .collection("likes")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val likedIds = snapshot?.documents?.mapNotNull { doc ->
                    val type = doc.getString("mediaType") ?: "movie"
                    val tmdbId = doc.getLong("tmdbId")?.toInt() ?: 0
                    type to tmdbId
                } ?: emptyList()
                trySend(likedIds)
            }
        awaitClose { subscription.remove() }
    }

    override suspend fun addComment(
        mediaId: String,
        userId: String,
        userName: String,
        avatarId: String,
        text: String
    ): Result<Unit> = runCatching {
        val commentData = mapOf(
            "userId" to userId,
            "userName" to userName,
            "avatarId" to avatarId,
            "text" to text,
            "createdAt" to FieldValue.serverTimestamp()
        )
        firestore.collection("media").document(mediaId)
            .collection("comments").add(commentData).await()
    }

    override fun getComments(mediaId: String): Flow<List<Comment>> = callbackFlow {
        val subscription = firestore.collection("media").document(mediaId)
            .collection("comments")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                val comments = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(CommentDto::class.java)?.toComment(doc.id)
                } ?: emptyList()
                trySend(comments)
            }
        awaitClose { subscription.remove() }
    }

    override suspend fun deleteComment(mediaId: String, commentId: String, userId: String): Result<Unit> = runCatching {
        val commentRef = firestore.collection("media").document(mediaId)
            .collection("comments").document(commentId)
        
        val doc = commentRef.get().await()
        if (doc.getString("userId") == userId) {
            commentRef.delete().await()
        } else {
            throw Exception("Unauthorized")
        }
    }

    override suspend fun updateUserInfoInComments(userId: String, newName: String, newAvatarId: String): Result<Unit> = runCatching {
        val commentsQuery = firestore.collectionGroup("comments")
            .whereEqualTo("userId", userId)
            .orderBy("createdAt")
            .get()
            .await()
        
        if (commentsQuery.isEmpty) return@runCatching

        val batch = firestore.batch()
        commentsQuery.documents.forEach { doc ->
            batch.update(doc.reference, mapOf(
                "userName" to newName,
                "avatarId" to newAvatarId
            ))
        }
        batch.commit().await()
    }
}

data class CommentDto(
    val userId: String = "",
    val userName: String = "",
    val avatarId: String = "",
    val text: String = "",
    val createdAt: com.google.firebase.Timestamp? = null
) {
    fun toComment(id: String) = Comment(
        id = id,
        userId = userId,
        userName = userName,
        avatarId = avatarId,
        text = text,
        createdAt = createdAt?.toDate()?.time ?: 0
    )
}
