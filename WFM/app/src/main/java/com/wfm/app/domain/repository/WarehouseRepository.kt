package com.wfm.app.domain.repository

import com.wfm.app.domain.model.*
import kotlinx.coroutines.flow.Flow

interface WarehouseRepository {
    // Stock
    fun getWarehouseStock(warehouseId: String): Flow<WarehouseStock>
    fun getAllWarehouseStocks(): Flow<List<WarehouseStock>>

    // GRN
    suspend fun createGRN(grn: GoodsReceiptNote): Result<Unit>
    fun getGRNList(): Flow<List<GoodsReceiptNote>>
    suspend fun updateGRNQCStatus(grnId: String, status: String, passedCount: Int): Result<Unit>

    // Challan
    suspend fun createChallan(challan: Challan): Result<Unit>
    fun getChallansByContractor(contractorId: String): Flow<List<Challan>>
    fun getAllChallans(): Flow<List<Challan>>
    suspend fun acknowledgeChallan(challanId: String, userId: String): Result<Unit>

    // Stock Movement
    suspend fun recordMovement(movement: StockMovement): Result<Unit>
    fun getMovementHistory(warehouseId: String): Flow<List<StockMovement>>

    // Reconciliation
    suspend fun getReconciliation(zone: String): InventoryReconciliation
    suspend fun getOverallReconciliation(): InventoryReconciliation
}
