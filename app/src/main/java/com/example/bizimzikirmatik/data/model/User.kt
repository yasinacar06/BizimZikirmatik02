package com.example.bizimzikirmatik.data.model

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val totalZikir: Int = 0,
    val hatimCount: Int = 0,
    val juzCounts: Map<String, Int> = emptyMap(),
    val zikirProgress: List<UserZikirProgress> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
)

data class UserZikirProgress(
    val name: String = "",
    val count: Int = 0,
    val target: Int = 0
)
