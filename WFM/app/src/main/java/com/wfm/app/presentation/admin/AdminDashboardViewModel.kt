package com.wfm.app.presentation.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wfm.app.domain.model.TaskStatus
import com.wfm.app.domain.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdminDashboardState(
    val totalTasks: Int = 0,
    val installedCount: Int = 0,
    val pendingCount: Int = 0,
    val rejectedCount: Int = 0,
    val teamStats: List<Triple<String, Int, Int>> = emptyList()
)

@HiltViewModel
class AdminDashboardViewModel @Inject constructor(
    private val taskRepository: TaskRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AdminDashboardState())
    val state: StateFlow<AdminDashboardState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            taskRepository.getAllTasks().collect { tasks ->
                val installed = tasks.count { it.status == TaskStatus.APPROVED || it.status == TaskStatus.MI_COMPLETED }
                val pending = tasks.count { it.status == TaskStatus.PENDING || it.status == TaskStatus.IN_PROGRESS }
                val rejected = tasks.count { it.status == TaskStatus.REJECTED }

                val teamMap = tasks.groupBy { it.assignedUserId }
                val teamStats = teamMap.map { (userId, userTasks) ->
                    val completed = userTasks.count { it.status == TaskStatus.APPROVED || it.status == TaskStatus.MI_COMPLETED }
                    Triple(userId.take(8), completed, userTasks.size)
                }

                _state.value = AdminDashboardState(
                    totalTasks = tasks.size,
                    installedCount = installed,
                    pendingCount = pending,
                    rejectedCount = rejected,
                    teamStats = teamStats
                )
            }
        }
    }
}
