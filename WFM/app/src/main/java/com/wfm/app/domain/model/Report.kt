package com.wfm.app.domain.model

data class ReportData(
    val totalAllocated: Int,
    val totalInstalled: Int,
    val totalPending: Int,
    val totalRejected: Int,
    val completionPercentage: Float,
    val rejectionRate: Float,
    val dailyInstallations: List<DailyCount>,
    val teamPerformance: List<TeamPerformance>
)

data class DailyCount(
    val date: String,
    val count: Int
)

data class TeamPerformance(
    val userId: String,
    val userName: String,
    val assigned: Int,
    val completed: Int,
    val rejected: Int,
    val pending: Int
)
