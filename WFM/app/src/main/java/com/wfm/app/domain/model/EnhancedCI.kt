package com.wfm.app.domain.model

data class EnhancedCISubmission(
    val id: String,
    val taskId: String,
    // Basic
    val consumerId: String, // K-number or CA number
    val consumerName: String,
    val consumerMobile: String,
    val address: String,
    // Location
    val latitude: Double,
    val longitude: Double,
    // Connection Details
    val sanctionedLoad: String, // e.g. "3 KW"
    val tariffCategory: TariffCategory,
    val connectionType: ConnectionType,
    val supplyType: SupplyType,
    // Existing Meter
    val existingMeterSerial: String?,
    val existingMeterMake: String?,
    val existingMeterClass: String?, // 1.0, 2.0
    val ctRatio: String?, // for HT consumers
    val existingSealNumber: String?,
    val mdi: String?, // Maximum Demand Indicator
    val lastThreeMonthsBilling: String?, // e.g. "450,520,380"
    // Site Assessment
    val accessibility: String, // EASY, DIFFICULT, INACCESSIBLE
    // Photos (multiple)
    val premisesPhotoPath: String,
    val meterLocationPhotoPath: String,
    val wiringPhotoPath: String?,
    val mcbPhotoPath: String?,
    val roadApproachPhotoPath: String?,
    // Consumer Acknowledgment
    val signaturePath: String?, // digital signature image
    // Meta
    val submittedBy: String,
    val submittedAt: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false
)

enum class TariffCategory { LT_1, LT_2, LT_3, HT_1, HT_2, AGRICULTURAL, TEMPORARY }
enum class ConnectionType { SINGLE_PHASE, THREE_PHASE, CT_OPERATED, HT }
enum class SupplyType { DOMESTIC, COMMERCIAL, INDUSTRIAL, AGRICULTURAL, PUBLIC_LIGHTING, MIXED }
