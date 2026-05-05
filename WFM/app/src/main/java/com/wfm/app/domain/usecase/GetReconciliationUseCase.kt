package com.wfm.app.domain.usecase

import com.wfm.app.domain.model.InventoryReconciliation
import com.wfm.app.domain.repository.WarehouseRepository
import javax.inject.Inject

class GetReconciliationUseCase @Inject constructor(
    private val warehouseRepository: WarehouseRepository
) {
    suspend operator fun invoke(zone: String?): InventoryReconciliation {
        return if (zone.isNullOrBlank()) {
            warehouseRepository.getOverallReconciliation()
        } else {
            warehouseRepository.getReconciliation(zone)
        }
    }
}
