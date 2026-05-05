package com.wfm.app.presentation.warehouse

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wfm.app.domain.model.InventoryReconciliation
import com.wfm.app.domain.usecase.GetReconciliationUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ReconciliationState(
    val selectedZone: String = "",
    val reconciliation: InventoryReconciliation = InventoryReconciliation("", 0, 0, 0, 0, 0, 0, 0),
    val isLoading: Boolean = false
)

@HiltViewModel
class ReconciliationViewModel @Inject constructor(
    private val getReconciliationUseCase: GetReconciliationUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(ReconciliationState())
    val state: StateFlow<ReconciliationState> = _state.asStateFlow()

    fun onZoneChange(zone: String) { _state.value = _state.value.copy(selectedZone = zone) }

    fun loadReconciliation() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            val result = getReconciliationUseCase(_state.value.selectedZone.ifBlank { null })
            _state.value = _state.value.copy(reconciliation = result, isLoading = false)
        }
    }
}
