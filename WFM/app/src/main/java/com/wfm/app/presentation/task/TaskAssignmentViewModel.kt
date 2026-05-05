package com.wfm.app.presentation.task

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wfm.app.domain.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TaskAssignmentState(
    val isLoading: Boolean = false,
    val message: String? = null,
    val isError: Boolean = false
)

@HiltViewModel
class TaskAssignmentViewModel @Inject constructor(
    private val taskRepository: TaskRepository
) : ViewModel() {

    private val _state = MutableStateFlow(TaskAssignmentState())
    val state: StateFlow<TaskAssignmentState> = _state.asStateFlow()

    fun assignTask(taskId: String, userId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, message = null)
            try {
                taskRepository.assignTask(taskId, userId)
                _state.value = _state.value.copy(isLoading = false, message = "Task assigned successfully", isError = false)
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false, message = e.message ?: "Assignment failed", isError = true)
            }
        }
    }
}
