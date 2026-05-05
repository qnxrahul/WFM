package com.wfm.app.presentation.task

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wfm.app.domain.usecase.GetAssignedTasksUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TaskListViewModel @Inject constructor(
    private val getAssignedTasksUseCase: GetAssignedTasksUseCase
) : ViewModel() {

    private val _tasks = MutableStateFlow<List<TaskUiModel>>(emptyList())
    val tasks = _tasks.asStateFlow()

    init {
        loadTasks()
    }

    private fun loadTasks() {
        viewModelScope.launch {
            getAssignedTasksUseCase().collect { taskList ->
                _tasks.value = taskList.map { task ->
                    TaskUiModel(
                        id = task.id,
                        consumerName = task.consumerName,
                        meterSerial = task.meterSerial,
                        status = task.status.name,
                        zone = task.zone,
                        division = task.division,
                        feeder = task.feeder,
                        requiresCI = task.requiresCI,
                        ciCompleted = task.ciCompleted
                    )
                }
            }
        }
    }
}
