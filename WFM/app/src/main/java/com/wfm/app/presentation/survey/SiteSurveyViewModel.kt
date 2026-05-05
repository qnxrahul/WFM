package com.wfm.app.presentation.survey

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wfm.app.domain.model.*
import com.wfm.app.domain.repository.AuthRepository
import com.wfm.app.domain.usecase.SubmitSiteSurveyUseCase
import com.wfm.app.util.CameraHelper
import com.wfm.app.util.LocationHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class SiteSurveyState(
    val consumerId: String = "", val consumerName: String = "", val consumerMobile: String = "",
    val dtName: String = "", val siteReadiness: String = "", val accessibility: String = "",
    val mcbSpaceAvailable: Boolean = false, val meterBoxAvailable: Boolean = false,
    val earthingAvailable: Boolean = false, val wiringCondition: String = "",
    val consentStatus: String = "", val latitude: Double = 0.0, val longitude: Double = 0.0,
    val premisesPhotoPath: String = "", val meterLocationPhotoPath: String = "",
    val remarks: String = "", val isCapturingGps: Boolean = false,
    val isLoading: Boolean = false, val error: String? = null, val isSubmitted: Boolean = false
)

@HiltViewModel
class SiteSurveyViewModel @Inject constructor(
    private val submitSurveyUseCase: SubmitSiteSurveyUseCase,
    private val authRepository: AuthRepository,
    private val locationHelper: LocationHelper,
    private val cameraHelper: CameraHelper
) : ViewModel() {

    private val _state = MutableStateFlow(SiteSurveyState())
    val state: StateFlow<SiteSurveyState> = _state.asStateFlow()

    fun onFieldChange(field: String, value: String) {
        _state.value = when (field) {
            "consumerId" -> _state.value.copy(consumerId = value)
            "consumerName" -> _state.value.copy(consumerName = value)
            "consumerMobile" -> _state.value.copy(consumerMobile = value)
            "dtName" -> _state.value.copy(dtName = value)
            "siteReadiness" -> _state.value.copy(siteReadiness = value)
            "accessibility" -> _state.value.copy(accessibility = value)
            "wiringCondition" -> _state.value.copy(wiringCondition = value)
            "consentStatus" -> _state.value.copy(consentStatus = value)
            "remarks" -> _state.value.copy(remarks = value)
            else -> _state.value
        }.copy(error = null)
    }

    fun onCheckChange(field: String, value: Boolean) {
        _state.value = when (field) {
            "mcb" -> _state.value.copy(mcbSpaceAvailable = value)
            "meterBox" -> _state.value.copy(meterBoxAvailable = value)
            "earthing" -> _state.value.copy(earthingAvailable = value)
            else -> _state.value
        }
    }

    fun captureGps() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isCapturingGps = true)
            try {
                val loc = locationHelper.getCurrentLocation()
                _state.value = _state.value.copy(latitude = loc.latitude, longitude = loc.longitude, isCapturingGps = false)
            } catch (e: Exception) {
                _state.value = _state.value.copy(isCapturingGps = false, error = "GPS failed: ${e.message}")
            }
        }
    }

    fun capturePhoto(type: String) {
        viewModelScope.launch {
            try {
                val file = cameraHelper.capturePhoto()
                _state.value = when (type) {
                    "premises" -> _state.value.copy(premisesPhotoPath = file.absolutePath)
                    "meterLocation" -> _state.value.copy(meterLocationPhotoPath = file.absolutePath)
                    else -> _state.value
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = "Photo failed: ${e.message}")
            }
        }
    }

    fun submit(taskId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            val user = authRepository.getCurrentUser().first() ?: run {
                _state.value = _state.value.copy(isLoading = false, error = "User not found"); return@launch
            }
            val survey = SiteSurvey(
                id = UUID.randomUUID().toString(), taskId = taskId,
                consumerId = _state.value.consumerId, consumerName = _state.value.consumerName,
                consumerMobile = _state.value.consumerMobile, dtId = "", dtName = _state.value.dtName,
                feederId = "", feederName = "",
                siteReadiness = SiteReadiness.valueOf(_state.value.siteReadiness.ifBlank { "NOT_READY" }),
                accessibility = AccessibilityStatus.valueOf(_state.value.accessibility.ifBlank { "EASY" }),
                mcbSpaceAvailable = _state.value.mcbSpaceAvailable,
                wiringCondition = _state.value.wiringCondition,
                meterBoxAvailable = _state.value.meterBoxAvailable,
                earthingAvailable = _state.value.earthingAvailable,
                consentStatus = ConsentStatus.valueOf(_state.value.consentStatus.ifBlank { "ABSENT" }),
                latitude = _state.value.latitude, longitude = _state.value.longitude,
                premisesPhotoPath = _state.value.premisesPhotoPath,
                meterLocationPhotoPath = _state.value.meterLocationPhotoPath,
                surveyedBy = user.id, remarks = _state.value.remarks.ifBlank { null }
            )
            submitSurveyUseCase(survey).fold(
                onSuccess = { _state.value = _state.value.copy(isLoading = false, isSubmitted = true) },
                onFailure = { e -> _state.value = _state.value.copy(isLoading = false, error = e.message) }
            )
        }
    }
}
