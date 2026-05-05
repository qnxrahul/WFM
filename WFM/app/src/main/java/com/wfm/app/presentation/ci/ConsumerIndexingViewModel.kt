package com.wfm.app.presentation.ci

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wfm.app.domain.model.CISubmission
import com.wfm.app.domain.model.TaskStatus
import com.wfm.app.domain.repository.AuthRepository
import com.wfm.app.domain.repository.TaskRepository
import com.wfm.app.domain.usecase.SubmitCIUseCase
import com.wfm.app.util.CameraHelper
import com.wfm.app.util.LocationHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class CIState(
    val consumerId: String = "",
    val consumerName: String = "",
    val address: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val photoPath: String = "",
    val isCapturingGps: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSubmitted: Boolean = false
)

@HiltViewModel
class ConsumerIndexingViewModel @Inject constructor(
    private val submitCIUseCase: SubmitCIUseCase,
    private val taskRepository: TaskRepository,
    private val authRepository: AuthRepository,
    private val locationHelper: LocationHelper,
    private val cameraHelper: CameraHelper
) : ViewModel() {

    private val _state = MutableStateFlow(CIState())
    val state: StateFlow<CIState> = _state.asStateFlow()

    fun onConsumerIdChange(value: String) { _state.value = _state.value.copy(consumerId = value, error = null) }
    fun onConsumerNameChange(value: String) { _state.value = _state.value.copy(consumerName = value, error = null) }
    fun onAddressChange(value: String) { _state.value = _state.value.copy(address = value, error = null) }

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
                _state.value = _state.value.copy(isCapturingGps = false, error = "GPS capture failed: ${e.message}")
            }
        }
    }

    fun capturePhoto() {
        viewModelScope.launch {
            try {
                val file = cameraHelper.capturePhoto()
                _state.value = _state.value.copy(photoPath = file.absolutePath)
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

            val submission = CISubmission(
                id = UUID.randomUUID().toString(),
                taskId = taskId,
                consumerId = _state.value.consumerId,
                consumerName = _state.value.consumerName,
                address = _state.value.address,
                latitude = _state.value.latitude,
                longitude = _state.value.longitude,
                photoPath = _state.value.photoPath,
                submittedBy = user.id
            )

            val result = submitCIUseCase(submission)
            result.fold(
                onSuccess = { _state.value = _state.value.copy(isLoading = false, isSubmitted = true) },
                onFailure = { e -> _state.value = _state.value.copy(isLoading = false, error = e.message) }
            )
        }
    }

    fun skipCI() {
        _state.value = _state.value.copy(isSubmitted = true)
    }
}
