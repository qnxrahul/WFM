package com.wfm.app.data.repository

import com.wfm.app.data.local.dao.WarehouseDao
import com.wfm.app.data.local.entity.*
import com.wfm.app.domain.model.*
import com.wfm.app.domain.repository.WarehouseRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WarehouseRepositoryImpl @Inject constructor(
    private val warehouseDao: WarehouseDao,
    private val supabaseClient: SupabaseClient
) : WarehouseRepository {

    override fun getWarehouseStock(warehouseId: String): Flow<WarehouseStock> {
        return warehouseDao.getWarehouseStock(warehouseId).map { entity ->
            entity?.let {
                WarehouseStock(it.id, it.warehouseId, it.warehouseName, it.zone, it.totalStock, it.issuedStock, it.availableStock, it.damagedStock)
            } ?: WarehouseStock("", warehouseId, "", "", 0, 0, 0, 0)
        }
    }

    override fun getAllWarehouseStocks(): Flow<List<WarehouseStock>> {
        return warehouseDao.getAllStocks().map { list ->
            list.map { WarehouseStock(it.id, it.warehouseId, it.warehouseName, it.zone, it.totalStock, it.issuedStock, it.availableStock, it.damagedStock) }
        }
    }

    override suspend fun createGRN(grn: GoodsReceiptNote): Result<Unit> {
        return try {
            val entity = GRNEntity(
                id = grn.id, grnNumber = grn.grnNumber, receivedDate = grn.receivedDate,
                receivedBy = grn.receivedBy, supplierName = grn.supplierName,
                totalQuantity = grn.totalQuantity, meterType = grn.meterType,
                meterMake = grn.meterMake, batchNumber = grn.batchNumber,
                invoiceNumber = grn.invoiceNumber, qcStatus = grn.qcStatus,
                qcSampleSize = grn.qcSampleSize, qcPassedCount = grn.qcPassedCount,
                remarks = grn.remarks, serialNumbersJson = Json.encodeToString(kotlinx.serialization.builtins.ListSerializer(kotlinx.serialization.builtins.serializer<String>()), grn.serialNumbers),
                createdAt = grn.createdAt
            )
            warehouseDao.insertGRN(entity)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getGRNList(): Flow<List<GoodsReceiptNote>> {
        return warehouseDao.getAllGRN().map { list ->
            list.map { entity ->
                GoodsReceiptNote(
                    id = entity.id, grnNumber = entity.grnNumber, receivedDate = entity.receivedDate,
                    receivedBy = entity.receivedBy, supplierName = entity.supplierName,
                    totalQuantity = entity.totalQuantity, meterType = entity.meterType,
                    meterMake = entity.meterMake, batchNumber = entity.batchNumber,
                    invoiceNumber = entity.invoiceNumber, qcStatus = entity.qcStatus,
                    qcSampleSize = entity.qcSampleSize, qcPassedCount = entity.qcPassedCount,
                    remarks = entity.remarks,
                    serialNumbers = try { Json.decodeFromString(entity.serialNumbersJson) } catch (e: Exception) { emptyList() },
                    createdAt = entity.createdAt
                )
            }
        }
    }

    override suspend fun updateGRNQCStatus(grnId: String, status: String, passedCount: Int): Result<Unit> {
        return try {
            warehouseDao.updateGRNQC(grnId, status, passedCount)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createChallan(challan: Challan): Result<Unit> {
        return try {
            val entity = ChallanEntity(
                id = challan.id, challanNumber = challan.challanNumber,
                fromWarehouse = challan.fromWarehouse, toContractor = challan.toContractor,
                toContractorName = challan.toContractorName, dispatchDate = challan.dispatchDate,
                meterCount = challan.meterCount, meterType = challan.meterType,
                serialNumbersJson = Json.encodeToString(kotlinx.serialization.builtins.ListSerializer(kotlinx.serialization.builtins.serializer<String>()), challan.serialNumbers),
                status = challan.status.name, acknowledgedAt = challan.acknowledgedAt,
                acknowledgedBy = challan.acknowledgedBy, remarks = challan.remarks,
                createdAt = challan.createdAt
            )
            warehouseDao.insertChallan(entity)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getChallansByContractor(contractorId: String): Flow<List<Challan>> {
        return warehouseDao.getChallansByContractor(contractorId).map { list ->
            list.map { entity ->
                Challan(
                    id = entity.id, challanNumber = entity.challanNumber,
                    fromWarehouse = entity.fromWarehouse, toContractor = entity.toContractor,
                    toContractorName = entity.toContractorName, dispatchDate = entity.dispatchDate,
                    meterCount = entity.meterCount, meterType = entity.meterType,
                    serialNumbers = try { Json.decodeFromString(entity.serialNumbersJson) } catch (e: Exception) { emptyList() },
                    status = ChallanStatus.valueOf(entity.status),
                    acknowledgedAt = entity.acknowledgedAt, acknowledgedBy = entity.acknowledgedBy,
                    remarks = entity.remarks, createdAt = entity.createdAt
                )
            }
        }
    }

    override fun getAllChallans(): Flow<List<Challan>> {
        return warehouseDao.getAllChallans().map { list ->
            list.map { entity ->
                Challan(
                    id = entity.id, challanNumber = entity.challanNumber,
                    fromWarehouse = entity.fromWarehouse, toContractor = entity.toContractor,
                    toContractorName = entity.toContractorName, dispatchDate = entity.dispatchDate,
                    meterCount = entity.meterCount, meterType = entity.meterType,
                    serialNumbers = try { Json.decodeFromString(entity.serialNumbersJson) } catch (e: Exception) { emptyList() },
                    status = ChallanStatus.valueOf(entity.status),
                    acknowledgedAt = entity.acknowledgedAt, acknowledgedBy = entity.acknowledgedBy,
                    remarks = entity.remarks, createdAt = entity.createdAt
                )
            }
        }
    }

    override suspend fun acknowledgeChallan(challanId: String, userId: String): Result<Unit> {
        return try {
            warehouseDao.acknowledgeChallan(challanId, userId, System.currentTimeMillis())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun recordMovement(movement: StockMovement): Result<Unit> {
        return try {
            val entity = StockMovementEntity(
                id = movement.id, warehouseId = movement.warehouseId,
                type = movement.type.name, quantity = movement.quantity,
                meterSerialsJson = Json.encodeToString(kotlinx.serialization.builtins.ListSerializer(kotlinx.serialization.builtins.serializer<String>()), movement.meterSerials),
                referenceId = movement.referenceId, performedBy = movement.performedBy,
                performedAt = movement.performedAt, remarks = movement.remarks
            )
            warehouseDao.insertMovement(entity)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getMovementHistory(warehouseId: String): Flow<List<StockMovement>> {
        return warehouseDao.getMovementsByWarehouse(warehouseId).map { list ->
            list.map { entity ->
                StockMovement(
                    id = entity.id, warehouseId = entity.warehouseId,
                    type = StockMovementType.valueOf(entity.type), quantity = entity.quantity,
                    meterSerials = try { Json.decodeFromString(entity.meterSerialsJson) } catch (e: Exception) { emptyList() },
                    referenceId = entity.referenceId, performedBy = entity.performedBy,
                    performedAt = entity.performedAt, remarks = entity.remarks
                )
            }
        }
    }

    override suspend fun getReconciliation(zone: String): InventoryReconciliation {
        // In production, this would query aggregated data
        return InventoryReconciliation(zone = zone, totalReceived = 0, totalIssued = 0, totalInstalled = 0, totalReturned = 0, totalDamaged = 0, unaccounted = 0, inHand = 0)
    }

    override suspend fun getOverallReconciliation(): InventoryReconciliation {
        return InventoryReconciliation(zone = "ALL", totalReceived = 0, totalIssued = 0, totalInstalled = 0, totalReturned = 0, totalDamaged = 0, unaccounted = 0, inHand = 0)
    }
}
