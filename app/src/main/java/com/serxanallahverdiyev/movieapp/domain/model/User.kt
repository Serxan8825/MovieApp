package com.serxanallahverdiyev.movieapp.domain.model

data class User(
    val uid: String,
    val displayName: String,
    val email: String,
    val avatarId: String = "avatar_01",
    val createdAt: Long = System.currentTimeMillis()
)
