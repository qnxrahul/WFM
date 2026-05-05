package com.wfm.app.domain.usecase

import com.wfm.app.domain.model.DailyTarget
import com.wfm.app.domain.repository.SLARepository
import com.wfm.app.util.DateUtils
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetDailyTargetUseCase @Inject constructor(
    private val slaRepository: SLARepository
) {
    operator fun invoke(userId: String): Flow<DailyTarget?> {
        val today = DateUtils.todayString()
        return slaRepository.getMyDailyTarget(userId, today)
    }
}
