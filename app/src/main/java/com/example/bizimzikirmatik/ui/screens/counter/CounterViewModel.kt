package com.example.bizimzikirmatik.ui.screens.counter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bizimzikirmatik.data.Zikir
import com.example.bizimzikirmatik.data.ZikirHistory
import com.example.bizimzikirmatik.data.ZikirRepository
import com.example.bizimzikirmatik.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CounterViewModel @Inject constructor(
    private val zikirRepository: ZikirRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _zikir = MutableStateFlow<Zikir?>(null)
    val zikir: StateFlow<Zikir?> = _zikir.asStateFlow()

    val isVibrationEnabled = settingsRepository.isVibrationEnabled

    private var sessionCount = 0

    fun loadZikir(id: Int) {
        viewModelScope.launch {
            zikirRepository.getZikirById(id)?.let {
                _zikir.value = it
            }
        }
    }

    fun increment() {
        val currentZikir = _zikir.value ?: return
        val updatedZikir = currentZikir.copy(count = currentZikir.count + 1)
        _zikir.value = updatedZikir
        sessionCount++
        
        viewModelScope.launch {
            zikirRepository.updateZikir(updatedZikir)
        }
    }

    fun addManualCount(amount: Int) {
        val currentZikir = _zikir.value ?: return
        val updatedZikir = currentZikir.copy(count = currentZikir.count + amount)
        _zikir.value = updatedZikir
        sessionCount += amount
        
        viewModelScope.launch {
            zikirRepository.updateZikir(updatedZikir)
        }
    }

    override fun onCleared() {
        super.onCleared()
        saveSessionToHistory()
    }

    fun saveSessionToHistory() {
        val currentZikir = _zikir.value
        if (currentZikir != null && sessionCount > 0) {
            val finalCount = sessionCount
            sessionCount = 0 // Reset immediately to prevent double saving
            viewModelScope.launch {
                zikirRepository.insertZikirHistory(
                    ZikirHistory(
                        zikirId = currentZikir.id,
                        name = currentZikir.name,
                        count = finalCount
                    )
                )
            }
        }
    }

    fun reset() {
        val currentZikir = _zikir.value ?: return
        val updatedZikir = currentZikir.copy(count = 0)
        _zikir.value = updatedZikir
        viewModelScope.launch {
            zikirRepository.updateZikir(updatedZikir)
        }
    }

    fun updateTarget(newTarget: Int) {
        val currentZikir = _zikir.value ?: return
        val updatedZikir = currentZikir.copy(target = newTarget)
        _zikir.value = updatedZikir
        viewModelScope.launch {
            zikirRepository.updateZikir(updatedZikir)
        }
    }

    fun deleteZikir() {
        val currentZikir = _zikir.value ?: return
        viewModelScope.launch {
            zikirRepository.softDeleteZikir(currentZikir.id)
        }
    }
}
