package com.wfm.app.data.local.dao

import androidx.room.*
import com.wfm.app.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WarehouseDao {
    // Stock
    @Query("SELECT * FROM warehouse_stocks WHERE warehouseId = :warehouseId")
    fun getWarehouseStock(warehouseId: String): Flow<WarehouseStockEntity?>

    @Query("SELECT * FROM warehouse_stocks")
    fun getAllStocks(): Flow<List<WarehouseStockEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStock(stock: WarehouseStockEntity)

    @Update
    suspend fun updateStock(stock: WarehouseStockEntity)

    // GRN
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGRN(grn: GRNEntity)

    @Query("SELECT * FROM grn ORDER BY createdAt DESC")
    fun getAllGRN(): Flow<List<GRNEntity>>

    @Query("UPDATE grn SET qcStatus = :status, qcPassedCount = :passedCount WHERE id = :grnId")
    suspend fun updateGRNQC(grnId: String, status: String, passedCount: Int)

    // Challan
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChallan(challan: ChallanEntity)

    @Query("SELECT * FROM challans WHERE toContractor = :contractorId ORDER BY createdAt DESC")
    fun getChallansByContractor(contractorId: String): Flow<List<ChallanEntity>>

    @Query("SELECT * FROM challans ORDER BY createdAt DESC")
    fun getAllChallans(): Flow<List<ChallanEntity>>

    @Query("UPDATE challans SET status = 'ACKNOWLEDGED', acknowledgedAt = :timestamp, acknowledgedBy = :userId WHERE id = :challanId")
    suspend fun acknowledgeChallan(challanId: String, userId: String, timestamp: Long)

    // Stock Movements
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovement(movement: StockMovementEntity)

    @Query("SELECT * FROM stock_movements WHERE warehouseId = :warehouseId ORDER BY performedAt DESC")
    fun getMovementsByWarehouse(warehouseId: String): Flow<List<StockMovementEntity>>
}
