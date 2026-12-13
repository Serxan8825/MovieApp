package com.serxanallahverdiyev.movieapp.domain.repository

import kotlinx.coroutines.flow.Flow

interface SocialRepository {
    suspend fun toggleLike(userId: String, mediaId: String, mediaType: String, tmdbId: Int): Result<Unit>
    fun isLiked(userId: String, mediaId: String): Flow<Boolean>
    fun getLikeCount(mediaId: String): Flow<Int>
    suspend fun getLikedMediaIds(userId: String): Result<List<Pair<String, Int>>> // Pair of mediaType and tmdbId

    suspend fun addComment(
        mediaId: String,
        userId: String,
        userName: String,
        avatarId: String,
        text: String
    ): Result<Unit>
    
    fun getComments(mediaId: String): Flow<List<Comment>>
    suspend fun deleteComment(mediaId: String, commentId: String, userId: String): Result<Unit>
    suspend fun updateUserInfoInComments(userId: String, newName: String, newAvatarId: String): Result<Unit>
}

data class Comment(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val avatarId: String = "",
    val text: String = "",
    val createdAt: Long = 0
)
