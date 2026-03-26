package com.example.bizimzikirmatik.domain.repository

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val isDarkMode: Flow<Boolean>
    val isVibrationEnabled: Flow<Boolean>
    suspend fun setDarkMode(enabled: Boolean)
    suspend fun setVibrationEnabled(enabled: Boolean)
}
