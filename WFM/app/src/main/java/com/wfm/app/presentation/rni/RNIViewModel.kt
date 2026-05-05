package com.wfm.app.presentation.rni

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wfm.app.domain.model.RNI
import com.wfm.app.domain.model.RNICode
import com.wfm.app.domain.repository.AuthRepository
import com.wfm.app.domain.usecase.ReportRNIUseCase
import com.wfm.app.util.CameraHelper
import com.wfm.app.util.LocationHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class RNIState(
    val selectedCode: RNICode? = null,
    val customReason: String = "",
    val consumerName: String = "",
    val consumerAddress: String = "",
    val attemptNumber: Int = 1,
    val maxAttempts: Int = 3,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val photoPath: String = "",
    val remarks: String = "",
    val isCapturingGps: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSubmitted: Boolean = false
)

@HiltViewModel
class RNIViewModel @Inject constructor(
    private val reportRNIUseCase: ReportRNIUseCase,
    private val authRepository: AuthRepository,
    private val locationHelper: LocationHelper,
    private val cameraHelper: CameraHelper
) : ViewModel() {

    private val _state = MutableStateFlow(RNIState())
    val state: StateFlow<RNIState> = _state.asStateFlow()

    fun onCodeSelect(code: RNICode) { _state.value = _state.value.copy(selectedCode = code, error = null) }
    fun onCustomReasonChange(v: String) { _state.value = _state.value.copy(customReason = v) }
    fun onConsumerNameChange(v: String) { _state.value = _state.value.copy(consumerName = v) }
    fun onAddressChange(v: String) { _state.value = _state.value.copy(consumerAddress = v) }
    fun onRemarksChange(v: String) { _state.value = _state.value.copy(remarks = v) }

    fun captureGps() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isCapturingGps = true)
            try {
                val loc = locationHelper.getCurrentLocation()
                _state.value = _state.value.copy(latitude = loc.latitude, longitude = loc.longitude, isCapturingGps = false)
            } catch (e: Exception) {
                _state.value = _state.value.copy(isCapturingGps = false, error = "GPS failed")
            }
        }
    }

    fun capturePhoto() {
        viewModelScope.launch {
            try {
                val file = cameraHelper.capturePhoto()
                _state.value = _state.value.copy(photoPath = file.absolutePath)
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = "Photo failed")
            }
        }
    }

    fun submit(taskId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            val user = authRepository.getCurrentUser().first() ?: run {
                _state.value = _state.value.copy(isLoading = false, error = "User not found"); return@launch
            }
            val code = _state.value.selectedCode ?: run {
                _state.value = _state.value.copy(isLoading = false, error = "Select RNI reason"); return@launch
            }
            val rni = RNI(
                id = UUID.randomUUID().toString(), taskId = taskId,
                consumerId = "", consumerName = _state.value.consumerName,
                consumerAddress = _state.value.consumerAddress, rniCode = code,
                customReason = _state.value.customReason.ifBlank { null },
                photoPath = _state.value.photoPath,
                latitude = _state.value.latitude, longitude = _state.value.longitude,
                attemptNumber = _state.value.attemptNumber, maxAttempts = _state.value.maxAttempts,
                reportedBy = user.id, zone = "", division = "", feeder = ""
            )
            reportRNIUseCase(rni).fold(
                onSuccess = { _state.value = _state.value.copy(isLoading = false, isSubmitted = true) },
                onFailure = { e -> _state.value = _state.value.copy(isLoading = false, error = e.message) }
            )
        }
    }
}
