package com.example.bizimzikirmatik.ui.screens.quran

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bizimzikirmatik.data.CuzHistory
import com.example.bizimzikirmatik.data.ZikirRepository
import com.example.bizimzikirmatik.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QuranViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val zikirRepository: ZikirRepository
) : ViewModel() {
    private val _hatimCount = MutableStateFlow(0)
    val hatimCount: StateFlow<Int> = _hatimCount

    val cuzCounts = mutableStateListOf(*Array(30) { 0 })

    init {
        observeUserData()
    }

    private fun observeUserData() {
        viewModelScope.launch {
            authRepository.currentUser?.let { user ->
                authRepository.getUserById(user.uid).collectLatest { updatedUser ->
                    updatedUser?.let {
                        _hatimCount.value = it.hatimCount
                        for (i in 0 until 30) {
                            cuzCounts[i] = 0
                        }
                        it.juzCounts.forEach { (key, value) ->
                            val index = key.replace("cuz_", "").toIntOrNull()?.minus(1)
                            if (index != null && index in 0 until 30) {
                                cuzCounts[index] = value
                            }
                        }
                    }
                }
            }
        }
    }

    fun incrementHatim() {
        _hatimCount.value++
        syncWithFirestore()
    }

    fun decrementHatim() {
        if (_hatimCount.value > 0) {
            _hatimCount.value--
            syncWithFirestore()
        }
    }

    fun incrementCuz(index: Int) {
        if (index in 0 until 30) {
            cuzCounts[index]++
            syncWithFirestore()
            viewModelScope.launch {
                zikirRepository.insertCuzHistory(CuzHistory(cuzNumber = index + 1))
            }
        }
    }

    fun decrementCuz(index: Int) {
        if (index in 0 until 30 && cuzCounts[index] > 0) {
            cuzCounts[index]--
            syncWithFirestore()
        }
    }

    private fun syncWithFirestore() {
        val user = authRepository.currentUser ?: return
        viewModelScope.launch {
            val juzMap = mutableMapOf<String, Int>()
            cuzCounts.forEachIndexed { index, count ->
                if (count > 0) {
                    juzMap["cuz_${index + 1}"] = count
                }
            }
            
            val updatedUser = user.copy(
                hatimCount = _hatimCount.value,
                juzCounts = juzMap
            )
            authRepository.updateUserData(updatedUser)
        }
    }
}
