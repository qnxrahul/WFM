package com.wfm.app.domain.repository

import com.wfm.app.domain.model.ReportData

interface ReportRepository {
    suspend fun generateReport(startDate: Long, endDate: Long, zone: String?, division: String?): ReportData
    suspend fun exportToExcel(reportData: ReportData, filePath: String): String
}
