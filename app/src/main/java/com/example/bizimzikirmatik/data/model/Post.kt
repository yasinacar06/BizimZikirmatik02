package com.example.bizimzikirmatik.data.model

data class Post(
    val postId: String = "",
    val userId: String = "",
    val userName: String = "",
    val userPhoto: String = "",
    val content: String = "",
    val zikirCount: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)
