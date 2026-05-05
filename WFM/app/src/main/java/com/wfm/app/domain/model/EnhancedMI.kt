package com.wfm.app.domain.model

data class EnhancedMISubmission(
    val id: String,
    val taskId: String,
    // New Meter
    val newMeterSerial: String,
    val barcodeScanResult: String?,
    val simIccid: String?, // SIM/Module ICCID for GPRS meters
    val meterType: String, // 1-Phase, 3-Phase, CT-Operated
    // Old Meter
    val oldMeterSerial: String?,
    val oldMeterReading: String?,
    val oldMeterCondition: String?, // WORKING, STOPPED, DAMAGED, TAMPERED
    // Installation Details
    val installationType: InstallationType,
    val meterMountingHeight: String?, // in meters
    val newMeterInitialReading: String, // should be 000.00
    val newSealNumber: String,
    val ctRatio: String?, // for 3-phase
    val loadVerified: Boolean, // sanctioned load matches
    // MCB & Earthing
    val mcbInstalled: Boolean,
    val mcbRating: String?, // e.g. "32A"
    val mcbMake: String?,
    val earthingDone: Boolean,
    // Wire Replacement
    val wireReplaced: Boolean,
    val wireReplacementDetails: String?,
    // Communication
    val communicationTestPassed: Boolean?, // ping to HES
    val tamperStatusClear: Boolean, // initial tamper log clear
    // Location
    val latitude: Double,
    val longitude: Double,
    // Photos
    val photoBeforePath: String,
    val photoAfterPath: String,
    val sealPhotoPath: String?,
    val mcbPhotoPath: String?,
    val earthingPhotoPath: String?,
    // Consumer Verification
    val consumerOtpVerified: Boolean,
    val consumerSignaturePath: String?, // digital signature
    // Meta
    val submittedBy: String,
    val submittedAt: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false
)

enum class InstallationType { WALL_MOUNTED, POLE_MOUNTED, PILLAR_MOUNTED, DT_MOUNTED, INDOOR }
