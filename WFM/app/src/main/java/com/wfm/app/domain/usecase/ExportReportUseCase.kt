package com.wfm.app.domain.usecase

import com.wfm.app.domain.model.ReportData
import com.wfm.app.domain.repository.ReportRepository
import javax.inject.Inject

class ExportReportUseCase @Inject constructor(
    private val reportRepository: ReportRepository
) {
    suspend operator fun invoke(reportData: ReportData, filePath: String): Result<String> {
        if (filePath.isBlank()) return Result.failure(IllegalArgumentException("File path is required"))
        return try {
            val path = reportRepository.exportToExcel(reportData, filePath)
            Result.success(path)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
