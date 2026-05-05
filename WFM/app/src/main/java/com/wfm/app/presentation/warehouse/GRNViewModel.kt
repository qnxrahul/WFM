package com.wfm.app.presentation.warehouse

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wfm.app.domain.model.GoodsReceiptNote
import com.wfm.app.domain.usecase.CreateGRNUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class GRNState(
    val grnNumber: String = "",
    val supplierName: String = "",
    val invoiceNumber: String = "",
    val batchNumber: String = "",
    val quantity: String = "",
    val qcSampleSize: String = "10",
    val meterType: String = "",
    val meterMake: String = "",
    val serialNumbers: String = "",
    val remarks: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)

@HiltViewModel
class GRNViewModel @Inject constructor(
    private val createGRNUseCase: CreateGRNUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(GRNState())
    val state: StateFlow<GRNState> = _state.asStateFlow()

    fun onGrnNumberChange(v: String) { _state.value = _state.value.copy(grnNumber = v, error = null) }
    fun onSupplierChange(v: String) { _state.value = _state.value.copy(supplierName = v, error = null) }
    fun onInvoiceChange(v: String) { _state.value = _state.value.copy(invoiceNumber = v, error = null) }
    fun onBatchChange(v: String) { _state.value = _state.value.copy(batchNumber = v, error = null) }
    fun onQuantityChange(v: String) { _state.value = _state.value.copy(quantity = v, error = null) }
    fun onQcSampleChange(v: String) { _state.value = _state.value.copy(qcSampleSize = v, error = null) }
    fun onMeterTypeChange(v: String) { _state.value = _state.value.copy(meterType = v, error = null) }
    fun onMeterMakeChange(v: String) { _state.value = _state.value.copy(meterMake = v, error = null) }
    fun onSerialsChange(v: String) { _state.value = _state.value.copy(serialNumbers = v, error = null) }
    fun onRemarksChange(v: String) { _state.value = _state.value.copy(remarks = v) }

    fun submitGRN() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null, isSuccess = false)
            val serials = _state.value.serialNumbers.split(",", "\n").map { it.trim() }.filter { it.isNotBlank() }
            val qty = _state.value.quantity.toIntOrNull() ?: 0

            val grn = GoodsReceiptNote(
                id = UUID.randomUUID().toString(),
                grnNumber = _state.value.grnNumber,
                receivedDate = System.currentTimeMillis(),
                receivedBy = "", // Will be filled from auth
                supplierName = _state.value.supplierName,
                totalQuantity = qty,
                meterType = _state.value.meterType,
                meterMake = _state.value.meterMake,
                batchNumber = _state.value.batchNumber,
                invoiceNumber = _state.value.invoiceNumber,
                qcStatus = "PENDING",
                qcSampleSize = _state.value.qcSampleSize.toIntOrNull() ?: 10,
                qcPassedCount = 0,
                remarks = _state.value.remarks.ifBlank { null },
                serialNumbers = serials
            )

            val result = createGRNUseCase(grn)
            result.fold(
                onSuccess = { _state.value = _state.value.copy(isLoading = false, isSuccess = true) },
                onFailure = { e -> _state.value = _state.value.copy(isLoading = false, error = e.message) }
            )
        }
    }
}
