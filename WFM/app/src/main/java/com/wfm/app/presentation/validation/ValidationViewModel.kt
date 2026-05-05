package com.wfm.app.presentation.validation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wfm.app.domain.model.Validation
import com.wfm.app.domain.repository.AuthRepository
import com.wfm.app.domain.usecase.ValidateTaskUseCase
import com.wfm.app.domain.repository.ValidationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ValidationState(
    val validations: List<Validation> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class ValidationViewModel @Inject constructor(
    private val validateTaskUseCase: ValidateTaskUseCase,
    private val validationRepository: ValidationRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ValidationState())
    val state: StateFlow<ValidationState> = _state.asStateFlow()

    init {
        loadValidations()
    }

    private fun loadValidations() {
        viewModelScope.launch {
            authRepository.getCurrentUser().collect { user ->
                if (user != null) {
                    validationRepository.getPendingValidations(user.id).collect { validations ->
                        _state.value = _state.value.copy(validations = validations, isLoading = false)
                    }
                }
            }
        }
    }

    fun approve(validation: Validation) {
        viewModelScope.launch {
            validateTaskUseCase.approve(validation.id, validation.taskId)
            _state.value = _state.value.copy(
                validations = _state.value.validations.filter { it.id != validation.id }
            )
        }
    }

    fun reject(validation: Validation, reason: String) {
        viewModelScope.launch {
            validateTaskUseCase.reject(validation.id, validation.taskId, reason)
            _state.value = _state.value.copy(
                validations = _state.value.validations.filter { it.id != validation.id }
            )
        }
    }
}
