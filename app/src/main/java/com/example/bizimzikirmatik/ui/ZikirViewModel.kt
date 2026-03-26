package com.example.bizimzikirmatik.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bizimzikirmatik.data.Zikir
import com.example.bizimzikirmatik.data.ZikirRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ZikirViewModel(private val repository: ZikirRepository) : ViewModel() {

    val allZikirler: StateFlow<List<Zikir>> = repository.allActiveZikirler
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addZikir(name: String, target: Int) {
        viewModelScope.launch {
            repository.insertZikir(Zikir(name = name, target = target))
        }
    }

    fun incrementCount(zikir: Zikir) {
        viewModelScope.launch {
            repository.updateZikir(zikir.copy(count = zikir.count + 1))
        }
    }

    fun resetCount(zikir: Zikir) {
        viewModelScope.launch {
            repository.updateZikir(zikir.copy(count = 0))
        }
    }

    fun deleteZikir(zikir: Zikir) {
        viewModelScope.launch {
            repository.deleteZikir(zikir)
        }
    }
}

class ZikirViewModelFactory(private val repository: ZikirRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ZikirViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ZikirViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
