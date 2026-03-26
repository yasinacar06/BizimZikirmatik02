package com.example.bizimzikirmatik.data

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ZikirRepository @Inject constructor(private val zikirDao: ZikirDao) {
    val allActiveZikirler: Flow<List<Zikir>> = zikirDao.getAllActiveZikirler()

    suspend fun getZikirById(id: Int): Zikir? = zikirDao.getZikirById(id)

    suspend fun insertZikir(zikir: Zikir) = zikirDao.insertZikir(zikir)

    suspend fun updateZikir(zikir: Zikir) = zikirDao.updateZikir(zikir)

    suspend fun softDeleteZikir(id: Int) = zikirDao.softDeleteZikir(id)

    suspend fun deleteZikir(zikir: Zikir) = zikirDao.deleteZikir(zikir)

    // History
    val allZikirHistory: Flow<List<ZikirHistory>> = zikirDao.getAllZikirHistory()
    suspend fun insertZikirHistory(history: ZikirHistory) = zikirDao.insertZikirHistory(history)
    suspend fun clearZikirHistory() = zikirDao.clearZikirHistory()

    val allCuzHistory: Flow<List<CuzHistory>> = zikirDao.getAllCuzHistory()
    suspend fun insertCuzHistory(history: CuzHistory) = zikirDao.insertCuzHistory(history)
    suspend fun clearCuzHistory() = zikirDao.clearCuzHistory()
}
