package com.wfm.app.domain.model

enum class SiteReadiness { READY, NOT_READY, PARTIALLY_READY }
enum class AccessibilityStatus { EASY, DIFFICULT, INACCESSIBLE }
enum class ConsentStatus { GIVEN, REFUSED, ABSENT }

data class SiteSurvey(
    val id: String,
    val taskId: String,
    val consumerId: String,
    val consumerName: String,
    val consumerMobile: String,
    val dtId: String,
    val dtName: String,
    val feederId: String,
    val feederName: String,
    // Site Conditions
    val siteReadiness: SiteReadiness,
    val accessibility: AccessibilityStatus,
    val mcbSpaceAvailable: Boolean,
    val wiringCondition: String, // GOOD, POOR, UNSAFE, NO_WIRING
    val meterBoxAvailable: Boolean,
    val earthingAvailable: Boolean,
    // Consumer Consent
    val consentStatus: ConsentStatus,
    val consentPhotoPath: String? = null, // Photo of signed consent form
    val consentPhotoUrl: String? = null,
    // Location
    val latitude: Double,
    val longitude: Double,
    // Photos
    val premisesPhotoPath: String,
    val meterLocationPhotoPath: String,
    val wiringPhotoPath: String? = null,
    // Meta
    val surveyedBy: String,
    val surveyedAt: Long = System.currentTimeMillis(),
    val remarks: String? = null,
    val isSynced: Boolean = false
)
