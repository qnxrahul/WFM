package com.wfm.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "site_surveys")
data class SiteSurveyEntity(
    @PrimaryKey val id: String,
    val taskId: String,
    val consumerId: String,
    val consumerName: String,
    val consumerMobile: String,
    val dtId: String,
    val dtName: String,
    val feederId: String,
    val feederName: String,
    val siteReadiness: String,
    val accessibility: String,
    val mcbSpaceAvailable: Boolean,
    val wiringCondition: String,
    val meterBoxAvailable: Boolean,
    val earthingAvailable: Boolean,
    val consentStatus: String,
    val consentPhotoPath: String?,
    val consentPhotoUrl: String?,
    val latitude: Double,
    val longitude: Double,
    val premisesPhotoPath: String,
    val meterLocationPhotoPath: String,
    val wiringPhotoPath: String?,
    val surveyedBy: String,
    val surveyedAt: Long,
    val remarks: String?,
    val isSynced: Boolean = false
)
