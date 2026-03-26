package com.example.bizimzikirmatik.ui.screens.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bizimzikirmatik.data.Zikir
import com.example.bizimzikirmatik.data.ZikirRepository
import com.example.bizimzikirmatik.data.model.UserZikirProgress
import com.example.bizimzikirmatik.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FeedViewModel @Inject constructor(
    private val zikirRepository: ZikirRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    val zikirler: StateFlow<List<Zikir>> = zikirRepository.allActiveZikirler.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    init {
        // Run restoration only once
        viewModelScope.launch {
            val localZikirler = zikirRepository.allActiveZikirler.first()
            if (localZikirler.isEmpty()) {
                restoreFromFirebase()
            }
        }
        
        // Observe local zikirler and update social progress in background
        viewModelScope.launch {
            zikirler.collectLatest { list ->
                if (list.isNotEmpty()) {
                    updateSocialProgress(list)
                }
            }
        }
    }

    private suspend fun restoreFromFirebase() {
        val user = authRepository.currentUser ?: return
        authRepository.getUserById(user.uid).first()?.let { firebaseUser ->
            if (firebaseUser.zikirProgress.isNotEmpty()) {
                firebaseUser.zikirProgress.forEach { progress ->
                    zikirRepository.insertZikir(
                        Zikir(
                            name = progress.name,
                            count = progress.count,
                            target = progress.target
                        )
                    )
                }
            }
        }
    }

    private fun updateSocialProgress(list: List<Zikir>) {
        val user = authRepository.currentUser ?: return
        viewModelScope.launch {
            val progressList = list.map { 
                UserZikirProgress(
                    name = it.name,
                    count = it.count,
                    target = it.target
                )
            }
            authRepository.updateZikirProgress(user.uid, progressList)
        }
    }

    fun addZikir(name: String, target: Int) {
        viewModelScope.launch {
            zikirRepository.insertZikir(Zikir(name = name, target = target))
        }
    }

    fun deleteZikir(zikir: Zikir) {
        viewModelScope.launch {
            zikirRepository.softDeleteZikir(zikir.id)
        }
    }
}
