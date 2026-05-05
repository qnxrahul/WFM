package com.wfm.app.presentation.mi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wfm.app.domain.model.MISubmission
import com.wfm.app.domain.repository.AuthRepository
import com.wfm.app.domain.usecase.SubmitMIUseCase
import com.wfm.app.util.BarcodeScanner
import com.wfm.app.util.CameraHelper
import com.wfm.app.util.LocationHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class MIState(
    val newMeterSerial: String = "",
    val oldMeterSerial: String = "",
    val oldMeterReading: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val photoBeforePath: String = "",
    val photoAfterPath: String = "",
    val barcodeScanResult: String? = null,
    val isCapturingGps: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSubmitted: Boolean = false
)

@HiltViewModel
class MeterInstallationViewModel @Inject constructor(
    private val submitMIUseCase: SubmitMIUseCase,
    private val authRepository: AuthRepository,
    private val locationHelper: LocationHelper,
    private val cameraHelper: CameraHelper,
    private val barcodeScanner: BarcodeScanner
) : ViewModel() {

    private val _state = MutableStateFlow(MIState())
    val state: StateFlow<MIState> = _state.asStateFlow()

    fun onNewMeterSerialChange(value: String) { _state.value = _state.value.copy(newMeterSerial = value, error = null) }
    fun onOldMeterSerialChange(value: String) { _state.value = _state.value.copy(oldMeterSerial = value, error = null) }
    fun onOldMeterReadingChange(value: String) { _state.value = _state.value.copy(oldMeterReading = value, error = null) }

    fun scanBarcode() {
        // In a real implementation, this would open a camera preview with barcode analysis
        // For now, we simulate the barcode scanner callback
        viewModelScope.launch {
            _state.value = _state.value.copy(error = "Open camera to scan barcode")
        }
    }

    fun onBarcodeScanned(result: String) {
        _state.value = _state.value.copy(
            barcodeScanResult = result,
            newMeterSerial = result
        )
    }

    fun captureGps() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isCapturingGps = true)
            try {
                val location = locationHelper.getCurrentLocation()
                _state.value = _state.value.copy(
                    latitude = location.latitude,
                    longitude = location.longitude,
                    isCapturingGps = false
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(isCapturingGps = false, error = "GPS failed: ${e.message}")
            }
        }
    }

    fun capturePhotoBefore() {
        viewModelScope.launch {
            try {
                val file = cameraHelper.capturePhoto()
                _state.value = _state.value.copy(photoBeforePath = file.absolutePath)
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = "Photo capture failed: ${e.message}")
            }
        }
    }

    fun capturePhotoAfter() {
        viewModelScope.launch {
            try {
                val file = cameraHelper.capturePhoto()
                _state.value = _state.value.copy(photoAfterPath = file.absolutePath)
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = "Photo capture failed: ${e.message}")
            }
        }
    }

    fun submit(taskId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            val user = authRepository.getCurrentUser().first()
            if (user == null) {
                _state.value = _state.value.copy(isLoading = false, error = "User not found")
                return@launch
            }

            val submission = MISubmission(
                id = UUID.randomUUID().toString(),
                taskId = taskId,
                newMeterSerial = _state.value.newMeterSerial,
                oldMeterSerial = _state.value.oldMeterSerial.ifBlank { null },
                oldMeterReading = _state.value.oldMeterReading.ifBlank { null },
                latitude = _state.value.latitude,
                longitude = _state.value.longitude,
                photoBeforePath = _state.value.photoBeforePath,
                photoAfterPath = _state.value.photoAfterPath,
                barcodeScanResult = _state.value.barcodeScanResult,
                submittedBy = user.id
            )

            val result = submitMIUseCase(submission)
            result.fold(
                onSuccess = { _state.value = _state.value.copy(isLoading = false, isSubmitted = true) },
                onFailure = { e -> _state.value = _state.value.copy(isLoading = false, error = e.message) }
            )
        }
    }
}
