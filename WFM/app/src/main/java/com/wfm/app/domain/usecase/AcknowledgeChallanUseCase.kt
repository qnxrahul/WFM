package com.wfm.app.domain.usecase

import com.wfm.app.domain.repository.WarehouseRepository
import javax.inject.Inject

class AcknowledgeChallanUseCase @Inject constructor(
    private val warehouseRepository: WarehouseRepository
) {
    suspend operator fun invoke(challanId: String, userId: String): Result<Unit> {
        if (challanId.isBlank()) return Result.failure(IllegalArgumentException("Challan ID required"))
        return warehouseRepository.acknowledgeChallan(challanId, userId)
    }
}
