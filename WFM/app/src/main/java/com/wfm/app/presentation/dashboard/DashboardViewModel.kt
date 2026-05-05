package com.wfm.app.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wfm.app.domain.model.TaskStatus
import com.wfm.app.domain.model.UserRole
import com.wfm.app.domain.repository.AuthRepository
import com.wfm.app.domain.repository.TaskRepository
import com.wfm.app.domain.repository.ValidationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardState(
    val userName: String = "",
    val userRole: UserRole? = null,
    val totalTasks: Int = 0,
    val completedTasks: Int = 0,
    val pendingTasks: Int = 0,
    val rejectedTasks: Int = 0,
    val pendingValidations: Int = 0
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val taskRepository: TaskRepository,
    private val validationRepository: ValidationRepository
) : ViewModel() {

    private val _state = MutableStateFlow(DashboardState())
    val state: StateFlow<DashboardState> = _state.asStateFlow()

    init {
        loadDashboard()
    }

    private fun loadDashboard() {
        viewModelScope.launch {
            authRepository.getCurrentUser().collect { user ->
                if (user != null) {
                    _state.value = _state.value.copy(userName = user.name, userRole = user.role)

                    val tasksFlow = if (user.role == UserRole.ADMIN) {
                        taskRepository.getAllTasks()
                    } else {
                        taskRepository.getTasksByUser(user.id)
                    }

                    tasksFlow.collect { tasks ->
                        _state.value = _state.value.copy(
                            totalTasks = tasks.size,
                            completedTasks = tasks.count { it.status == TaskStatus.APPROVED || it.status == TaskStatus.MI_COMPLETED },
                            pendingTasks = tasks.count { it.status == TaskStatus.PENDING || it.status == TaskStatus.IN_PROGRESS },
                            rejectedTasks = tasks.count { it.status == TaskStatus.REJECTED }
                        )
                    }
                }
            }
        }

        viewModelScope.launch {
            authRepository.getCurrentUser().collect { user ->
                if (user != null && (user.role == UserRole.SUPERVISOR || user.role == UserRole.ADMIN)) {
                    validationRepository.getPendingValidations(user.id).collect { validations ->
                        _state.value = _state.value.copy(pendingValidations = validations.size)
                    }
                }
            }
        }
    }
}
