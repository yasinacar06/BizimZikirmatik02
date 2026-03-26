package com.example.bizimzikirmatik.ui.screens.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bizimzikirmatik.data.CuzHistory
import com.example.bizimzikirmatik.data.ZikirHistory
import com.example.bizimzikirmatik.data.ZikirRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReportsViewModel @Inject constructor(
    private val zikirRepository: ZikirRepository
) : ViewModel() {

    val zikirHistory: StateFlow<List<ZikirHistory>> = zikirRepository.allZikirHistory.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val cuzHistory: StateFlow<List<CuzHistory>> = zikirRepository.allCuzHistory.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun clearHistory() {
        viewModelScope.launch {
            zikirRepository.clearZikirHistory()
            zikirRepository.clearCuzHistory()
        }
    }
}
