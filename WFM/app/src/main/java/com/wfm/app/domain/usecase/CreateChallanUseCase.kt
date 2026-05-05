package com.wfm.app.domain.usecase

import com.wfm.app.domain.model.Challan
import com.wfm.app.domain.repository.WarehouseRepository
import javax.inject.Inject

class CreateChallanUseCase @Inject constructor(
    private val warehouseRepository: WarehouseRepository
) {
    suspend operator fun invoke(challan: Challan): Result<Unit> {
        if (challan.challanNumber.isBlank()) return Result.failure(IllegalArgumentException("Challan number required"))
        if (challan.serialNumbers.isEmpty()) return Result.failure(IllegalArgumentException("Must include meter serial numbers"))
        if (challan.toContractor.isBlank()) return Result.failure(IllegalArgumentException("Contractor required"))
        return warehouseRepository.createChallan(challan)
    }
}
