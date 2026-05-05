package com.wfm.app.presentation.task

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wfm.app.domain.model.Task
import com.wfm.app.domain.model.TaskStatus
import com.wfm.app.domain.usecase.GetAssignedTasksUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TaskListState(
    val allTasks: List<Task> = emptyList(),
    val filteredTasks: List<Task> = emptyList(),
    val selectedTab: Int = 0,
    val isLoading: Boolean = true
)

@HiltViewModel
class TaskListViewModel @Inject constructor(
    private val getAssignedTasksUseCase: GetAssignedTasksUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(TaskListState())
    val state: StateFlow<TaskListState> = _state.asStateFlow()

    init {
        loadTasks()
    }

    private fun loadTasks() {
        viewModelScope.launch {
            val flow = getAssignedTasksUseCase()
            flow.collect { tasks ->
                _state.value = _state.value.copy(allTasks = tasks, isLoading = false)
                applyFilter()
            }
        }
    }

    fun selectTab(index: Int) {
        _state.value = _state.value.copy(selectedTab = index)
        applyFilter()
    }

    private fun applyFilter() {
        val all = _state.value.allTasks
        val filtered = when (_state.value.selectedTab) {
            0 -> all
            1 -> all.filter { it.status == TaskStatus.PENDING }
            2 -> all.filter { it.status == TaskStatus.IN_PROGRESS || it.status == TaskStatus.CI_COMPLETED }
            3 -> all.filter { it.status == TaskStatus.APPROVED || it.status == TaskStatus.MI_COMPLETED || it.status == TaskStatus.SUBMITTED }
            4 -> all.filter { it.status == TaskStatus.REJECTED }
            else -> all
        }
        _state.value = _state.value.copy(filteredTasks = filtered)
    }
}
