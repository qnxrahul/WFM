package com.wfm.app.domain.model

data class DailyTarget(
    val userId: String,
    val userName: String,
    val date: String, // yyyy-MM-dd
    val targetCount: Int, // daily target (e.g., 8 meters)
    val completedCount: Int,
    val rniCount: Int,
    val rejectedCount: Int,
    val achievementPercentage: Float
)

data class SLAMetrics(
    val projectId: String,
    val projectName: String,
    val totalAllocated: Int,
    val targetPerDay: Int,
    val actualPerDay: Float,
    val daysElapsed: Int,
    val daysRemaining: Int,
    val expectedCompletion: Int, // based on current rate
    val slaDeadline: Long, // timestamp
    val onTrack: Boolean,
    val delayDays: Int // how many days behind schedule
)

data class WorkerPerformance(
    val userId: String,
    val userName: String,
    val totalAssigned: Int,
    val totalCompleted: Int,
    val totalRNI: Int,
    val averagePerDay: Float,
    val targetPerDay: Int,
    val achievementRate: Float, // completed / target * 100
    val streakDays: Int, // consecutive days meeting target
    val lastActiveDate: String
)
