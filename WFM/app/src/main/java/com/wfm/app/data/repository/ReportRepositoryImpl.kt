package com.wfm.app.data.repository

import com.wfm.app.data.local.dao.TaskDao
import com.wfm.app.domain.model.*
import com.wfm.app.domain.repository.ReportRepository
import com.wfm.app.util.ExcelExporter
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReportRepositoryImpl @Inject constructor(
    private val taskDao: TaskDao,
    private val excelExporter: ExcelExporter
) : ReportRepository {

    override suspend fun generateReport(startDate: Long, endDate: Long, zone: String?, division: String?): ReportData {
        val allTasks = taskDao.getAllTasks().first()
        val filtered = allTasks.filter { task ->
            val inRange = task.createdAt in startDate..endDate
            val inZone = zone.isNullOrBlank() || task.zone == zone
            val inDivision = division.isNullOrBlank() || task.division == division
            inRange && inZone && inDivision
        }

        val totalAllocated = filtered.size
        val installed = filtered.count { it.status == TaskStatus.APPROVED.name || it.status == TaskStatus.MI_COMPLETED.name }
        val pending = filtered.count { it.status == TaskStatus.PENDING.name || it.status == TaskStatus.IN_PROGRESS.name }
        val rejected = filtered.count { it.status == TaskStatus.REJECTED.name }

        val dailyMap = filtered.groupBy {
            java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date(it.createdAt))
        }
        val dailyInstallations = dailyMap.map { (date, tasks) ->
            DailyCount(date, tasks.count { it.status == TaskStatus.APPROVED.name || it.status == TaskStatus.MI_COMPLETED.name })
        }.sortedBy { it.date }

        val teamMap = filtered.groupBy { it.assignedUserId }
        val teamPerformance = teamMap.map { (userId, tasks) ->
            TeamPerformance(
                userId = userId,
                userName = userId,
                assigned = tasks.size,
                completed = tasks.count { it.status == TaskStatus.APPROVED.name || it.status == TaskStatus.MI_COMPLETED.name },
                rejected = tasks.count { it.status == TaskStatus.REJECTED.name },
                pending = tasks.count { it.status == TaskStatus.PENDING.name || it.status == TaskStatus.IN_PROGRESS.name }
            )
        }

        return ReportData(
            totalAllocated = totalAllocated,
            totalInstalled = installed,
            totalPending = pending,
            totalRejected = rejected,
            completionPercentage = if (totalAllocated > 0) (installed.toFloat() / totalAllocated) * 100 else 0f,
            rejectionRate = if (totalAllocated > 0) (rejected.toFloat() / totalAllocated) * 100 else 0f,
            dailyInstallations = dailyInstallations,
            teamPerformance = teamPerformance
        )
    }

    override suspend fun exportToExcel(reportData: ReportData, filePath: String): String {
        return excelExporter.export(reportData, filePath)
    }
}
