package com.wfm.app.presentation.warehouse

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wfm.app.domain.model.Challan
import com.wfm.app.domain.repository.WarehouseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WarehouseState(
    val totalReceived: Int = 0,
    val availableStock: Int = 0,
    val issuedStock: Int = 0,
    val installedStock: Int = 0,
    val recentChallans: List<Challan> = emptyList(),
    val isLoading: Boolean = false
)

@HiltViewModel
class WarehouseViewModel @Inject constructor(
    private val warehouseRepository: WarehouseRepository
) : ViewModel() {

    private val _state = MutableStateFlow(WarehouseState())
    val state: StateFlow<WarehouseState> = _state.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            warehouseRepository.getAllWarehouseStocks().collect { stocks ->
                val total = stocks.sumOf { it.totalStock }
                val available = stocks.sumOf { it.availableStock }
                val issued = stocks.sumOf { it.issuedStock }
                _state.value = _state.value.copy(
                    totalReceived = total,
                    availableStock = available,
                    issuedStock = issued,
                    isLoading = false
                )
            }
        }
        viewModelScope.launch {
            warehouseRepository.getAllChallans().collect { challans ->
                _state.value = _state.value.copy(recentChallans = challans.take(5))
            }
        }
    }
}
