package com.wfm.app.domain.usecase

import com.wfm.app.domain.model.ReportData
import com.wfm.app.domain.repository.ReportRepository
import javax.inject.Inject

class GenerateReportUseCase @Inject constructor(
    private val reportRepository: ReportRepository
) {
    suspend operator fun invoke(startDate: Long, endDate: Long, zone: String?, division: String?): Result<ReportData> {
        if (startDate > endDate) return Result.failure(IllegalArgumentException("Start date must be before end date"))
        return try {
            val report = reportRepository.generateReport(startDate, endDate, zone, division)
            Result.success(report)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
