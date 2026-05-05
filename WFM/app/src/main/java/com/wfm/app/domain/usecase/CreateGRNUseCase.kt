package com.wfm.app.domain.usecase

import com.wfm.app.domain.model.GoodsReceiptNote
import com.wfm.app.domain.repository.WarehouseRepository
import javax.inject.Inject

class CreateGRNUseCase @Inject constructor(
    private val warehouseRepository: WarehouseRepository
) {
    suspend operator fun invoke(grn: GoodsReceiptNote): Result<Unit> {
        if (grn.grnNumber.isBlank()) return Result.failure(IllegalArgumentException("GRN number required"))
        if (grn.totalQuantity <= 0) return Result.failure(IllegalArgumentException("Quantity must be > 0"))
        if (grn.serialNumbers.size != grn.totalQuantity) return Result.failure(IllegalArgumentException("Serial numbers count must match quantity"))
        return warehouseRepository.createGRN(grn)
    }
}
