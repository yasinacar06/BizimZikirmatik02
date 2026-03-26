package com.example.bizimzikirmatik.domain.repository

import com.example.bizimzikirmatik.data.model.Post
import kotlinx.coroutines.flow.Flow

interface PostRepository {
    fun getAllPosts(): Flow<List<Post>>
    fun getUserPosts(userId: String): Flow<List<Post>>
    suspend fun createPost(content: String, zikirCount: Int): Result<Unit>
    suspend fun deletePost(postId: String): Result<Unit>
}
