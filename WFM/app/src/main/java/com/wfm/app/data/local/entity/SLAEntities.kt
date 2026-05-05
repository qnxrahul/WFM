package com.wfm.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_targets")
data class DailyTargetEntity(
    @PrimaryKey val id: String, // usedId_date
    val userId: String,
    val userName: String,
    val date: String,
    val targetCount: Int,
    val completedCount: Int,
    val rniCount: Int,
    val rejectedCount: Int
)

@Entity(tableName = "hierarchy_nodes")
data class HierarchyNodeEntity(
    @PrimaryKey val id: String,
    val name: String,
    val level: String,
    val parentId: String?,
    val code: String?
)
