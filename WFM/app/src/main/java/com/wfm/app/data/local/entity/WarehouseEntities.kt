package com.wfm.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "warehouse_stocks")
data class WarehouseStockEntity(
    @PrimaryKey val id: String,
    val warehouseId: String,
    val warehouseName: String,
    val zone: String,
    val totalStock: Int,
    val issuedStock: Int,
    val availableStock: Int,
    val damagedStock: Int
)

@Entity(tableName = "grn")
data class GRNEntity(
    @PrimaryKey val id: String,
    val grnNumber: String,
    val receivedDate: Long,
    val receivedBy: String,
    val supplierName: String,
    val totalQuantity: Int,
    val meterType: String,
    val meterMake: String,
    val batchNumber: String,
    val invoiceNumber: String,
    val qcStatus: String,
    val qcSampleSize: Int,
    val qcPassedCount: Int,
    val remarks: String?,
    val serialNumbersJson: String, // JSON array of serial numbers
    val createdAt: Long,
    val isSynced: Boolean = false
)

@Entity(tableName = "challans")
data class ChallanEntity(
    @PrimaryKey val id: String,
    val challanNumber: String,
    val fromWarehouse: String,
    val toContractor: String,
    val toContractorName: String,
    val dispatchDate: Long,
    val meterCount: Int,
    val meterType: String,
    val serialNumbersJson: String,
    val status: String,
    val acknowledgedAt: Long?,
    val acknowledgedBy: String?,
    val remarks: String?,
    val createdAt: Long,
    val isSynced: Boolean = false
)

@Entity(tableName = "stock_movements")
data class StockMovementEntity(
    @PrimaryKey val id: String,
    val warehouseId: String,
    val type: String,
    val quantity: Int,
    val meterSerialsJson: String,
    val referenceId: String,
    val performedBy: String,
    val performedAt: Long,
    val remarks: String?,
    val isSynced: Boolean = false
)
