package com.wfm.app.domain.model

enum class RNICode(val description: String) {
    RNI_01("Premises locked"),
    RNI_02("Consumer refused"),
    RNI_03("Meter box not ready"),
    RNI_04("Wiring unsafe"),
    RNI_05("Access road blocked"),
    RNI_06("Meter already smart"),
    RNI_07("Connection disconnected"),
    RNI_08("Disputed consumer"),
    RNI_09("Consumer absent - multiple visits"),
    RNI_10("Structural issue - cannot mount meter"),
    RNI_11("Premises demolished"),
    RNI_12("Duplicate entry in system"),
    RNI_OTHER("Other reason")
}

enum class RNIStatus { OPEN, REVISIT_SCHEDULED, ESCALATED, CLOSED, RESOLVED }

data class RNI(
    val id: String,
    val taskId: String,
    val consumerId: String,
    val consumerName: String,
    val consumerAddress: String,
    val rniCode: RNICode,
    val customReason: String? = null, // if RNI_OTHER
    val status: RNIStatus = RNIStatus.OPEN,
    val photoPath: String,
    val photoUrl: String? = null,
    val latitude: Double,
    val longitude: Double,
    val attemptNumber: Int = 1, // 1st, 2nd, 3rd visit
    val maxAttempts: Int = 3,
    val revisitDate: Long? = null, // scheduled revisit
    val escalatedTo: String? = null, // escalated to whom
    val escalationRemarks: String? = null,
    val reportedBy: String,
    val reportedAt: Long = System.currentTimeMillis(),
    val resolvedAt: Long? = null,
    val resolvedBy: String? = null,
    val zone: String,
    val division: String,
    val feeder: String,
    val isSynced: Boolean = false
)

data class RNISummary(
    val totalRNI: Int,
    val openCount: Int,
    val revisitScheduled: Int,
    val escalatedCount: Int,
    val resolvedCount: Int,
    val closedCount: Int,
    val byCode: Map<RNICode, Int>
)
