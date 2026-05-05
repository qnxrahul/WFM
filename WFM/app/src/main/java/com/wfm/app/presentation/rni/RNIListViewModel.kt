package com.wfm.app.presentation.rni

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wfm.app.domain.model.RNI
import com.wfm.app.domain.repository.RNIRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RNIListViewModel @Inject constructor(
    private val rniRepository: RNIRepository
) : ViewModel() {

    val rniList: StateFlow<List<RNI>> = rniRepository.getAllRNI()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun scheduleRevisit(rniId: String) {
        viewModelScope.launch {
            val revisitDate = System.currentTimeMillis() + (3 * 24 * 60 * 60 * 1000L) // 3 days later
            rniRepository.scheduleRevisit(rniId, revisitDate)
        }
    }

    fun escalate(rniId: String) {
        viewModelScope.launch {
            rniRepository.escalateRNI(rniId, "UGVCL_OFFICE", "Max attempts reached")
        }
    }
}
