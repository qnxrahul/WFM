package com.wfm.app.presentation.sla

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wfm.app.domain.model.WorkerPerformance
import com.wfm.app.domain.repository.AuthRepository
import com.wfm.app.domain.repository.SLARepository
import com.wfm.app.util.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SLAState(
    val todayTarget: Int = 8,
    val todayCompleted: Int = 0,
    val todayRNI: Int = 0,
    val todayProgress: Float = 0f,
    val averagePerDay: Float = 0f,
    val streakDays: Int = 0,
    val teamPerformance: List<WorkerPerformance> = emptyList()
)

@HiltViewModel
class SLADashboardViewModel @Inject constructor(
    private val slaRepository: SLARepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SLAState())
    val state: StateFlow<SLAState> = _state.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            val user = authRepository.getCurrentUser().first() ?: return@launch
            val today = DateUtils.todayString()

            slaRepository.getMyDailyTarget(user.id, today).collect { target ->
                if (target != null) {
                    _state.value = _state.value.copy(
                        todayTarget = target.targetCount,
                        todayCompleted = target.completedCount,
                        todayRNI = target.rniCount,
                        todayProgress = if (target.targetCount > 0) target.completedCount.toFloat() / target.targetCount else 0f
                    )
                }
            }
        }
    }
}
