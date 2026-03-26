package com.example.bizimzikirmatik.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "zikirler")
data class Zikir(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val count: Int = 0,
    val target: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false // Soft delete for history purposes
)

@Entity(tableName = "zikir_history")
data class ZikirHistory(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val zikirId: Int,
    val name: String,
    val count: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "cuz_history")
data class CuzHistory(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val cuzNumber: Int,
    val timestamp: Long = System.currentTimeMillis()
)
