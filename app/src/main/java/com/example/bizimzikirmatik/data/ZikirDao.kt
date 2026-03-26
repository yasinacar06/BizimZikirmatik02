package com.example.bizimzikirmatik.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ZikirDao {
    @Query("SELECT * FROM zikirler WHERE isDeleted = 0 ORDER BY createdAt DESC")
    fun getAllActiveZikirler(): Flow<List<Zikir>>

    @Query("SELECT * FROM zikirler WHERE id = :id")
    suspend fun getZikirById(id: Int): Zikir?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertZikir(zikir: Zikir)

    @Update
    suspend fun updateZikir(zikir: Zikir)

    @Query("UPDATE zikirler SET isDeleted = 1 WHERE id = :id")
    suspend fun softDeleteZikir(id: Int)

    @Delete
    suspend fun deleteZikir(zikir: Zikir)

    // History
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertZikirHistory(history: ZikirHistory)

    @Query("SELECT * FROM zikir_history ORDER BY timestamp DESC")
    fun getAllZikirHistory(): Flow<List<ZikirHistory>>

    @Query("DELETE FROM zikir_history")
    suspend fun clearZikirHistory()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCuzHistory(history: CuzHistory)

    @Query("SELECT * FROM cuz_history ORDER BY timestamp DESC")
    fun getAllCuzHistory(): Flow<List<CuzHistory>>

    @Query("DELETE FROM cuz_history")
    suspend fun clearCuzHistory()
}
