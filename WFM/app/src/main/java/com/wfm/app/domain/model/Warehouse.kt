package com.wfm.app.domain.model

enum class StockMovementType { RECEIVED, DISPATCHED, ISSUED, RETURNED, DAMAGED }
enum class ChallanStatus { DRAFT, SENT, ACKNOWLEDGED, DISPUTED }

data class WarehouseStock(
    val id: String,
    val warehouseId: String,
    val warehouseName: String,
    val zone: String,
    val totalStock: Int,
    val issuedStock: Int,
    val availableStock: Int,
    val damagedStock: Int
)

data class GoodsReceiptNote(
    val id: String,
    val grnNumber: String,
    val receivedDate: Long,
    val receivedBy: String,
    val supplierName: String,
    val totalQuantity: Int,
    val meterType: String, // 1-phase, 3-phase
    val meterMake: String,
    val batchNumber: String,
    val invoiceNumber: String,
    val qcStatus: String, // PENDING, PASSED, FAILED
    val qcSampleSize: Int,
    val qcPassedCount: Int,
    val remarks: String? = null,
    val serialNumbers: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
)

data class Challan(
    val id: String,
    val challanNumber: String,
    val fromWarehouse: String,
    val toContractor: String,
    val toContractorName: String,
    val dispatchDate: Long,
    val meterCount: Int,
    val meterType: String,
    val serialNumbers: List<String>,
    val status: ChallanStatus = ChallanStatus.DRAFT,
    val acknowledgedAt: Long? = null,
    val acknowledgedBy: String? = null,
    val remarks: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

data class StockMovement(
    val id: String,
    val warehouseId: String,
    val type: StockMovementType,
    val quantity: Int,
    val meterSerials: List<String>,
    val referenceId: String, // GRN ID or Challan ID
    val performedBy: String,
    val performedAt: Long = System.currentTimeMillis(),
    val remarks: String? = null
)

data class InventoryReconciliation(
    val zone: String,
    val totalReceived: Int,
    val totalIssued: Int,
    val totalInstalled: Int,
    val totalReturned: Int,
    val totalDamaged: Int,
    val unaccounted: Int, // received - (installed + returned + damaged + in-hand)
    val inHand: Int // issued but not yet installed
)
