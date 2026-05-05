package com.wfm.app.presentation.warehouse

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wfm.app.domain.model.Challan
import com.wfm.app.domain.repository.AuthRepository
import com.wfm.app.domain.repository.WarehouseRepository
import com.wfm.app.domain.usecase.AcknowledgeChallanUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChallanState(
    val challans: List<Challan> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ChallanViewModel @Inject constructor(
    private val warehouseRepository: WarehouseRepository,
    private val acknowledgeChallanUseCase: AcknowledgeChallanUseCase,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ChallanState())
    val state: StateFlow<ChallanState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            warehouseRepository.getAllChallans().collect { challans ->
                _state.value = _state.value.copy(challans = challans)
            }
        }
    }

    fun acknowledgeChallan(challanId: String) {
        viewModelScope.launch {
            val user = authRepository.getCurrentUser().first()
            if (user != null) {
                acknowledgeChallanUseCase(challanId, user.id)
            }
        }
    }
}
