package com.wfm.app.presentation.meterreturn

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wfm.app.domain.model.MeterReturnSubmission
import com.wfm.app.domain.repository.AuthRepository
import com.wfm.app.domain.usecase.SubmitMeterReturnUseCase
import com.wfm.app.util.CameraHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class MeterReturnState(
    val oldMeterSerial: String = "",
    val oldMeterReading: String = "",
    val condition: String = "",
    val photoPath: String = "",
    val returnedTo: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSubmitted: Boolean = false
)

@HiltViewModel
class MeterReturnViewModel @Inject constructor(
    private val submitMeterReturnUseCase: SubmitMeterReturnUseCase,
    private val authRepository: AuthRepository,
    private val cameraHelper: CameraHelper
) : ViewModel() {

    private val _state = MutableStateFlow(MeterReturnState())
    val state: StateFlow<MeterReturnState> = _state.asStateFlow()

    fun onOldMeterSerialChange(value: String) { _state.value = _state.value.copy(oldMeterSerial = value, error = null) }
    fun onOldMeterReadingChange(value: String) { _state.value = _state.value.copy(oldMeterReading = value, error = null) }
    fun onConditionChange(value: String) { _state.value = _state.value.copy(condition = value, error = null) }
    fun onReturnedToChange(value: String) { _state.value = _state.value.copy(returnedTo = value, error = null) }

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

            val submission = MeterReturnSubmission(
                id = UUID.randomUUID().toString(),
                taskId = taskId,
                oldMeterSerial = _state.value.oldMeterSerial,
                oldMeterReading = _state.value.oldMeterReading,
                condition = _state.value.condition,
                photoPath = _state.value.photoPath,
                returnedTo = _state.value.returnedTo,
                submittedBy = user.id
            )

            val result = submitMeterReturnUseCase(submission)
            result.fold(
                onSuccess = { _state.value = _state.value.copy(isLoading = false, isSubmitted = true) },
                onFailure = { e -> _state.value = _state.value.copy(isLoading = false, error = e.message) }
            )
        }
    }
}
