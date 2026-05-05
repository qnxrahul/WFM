package com.wfm.app.domain.usecase

import com.wfm.app.domain.repository.MeterRepository
import javax.inject.Inject

class ImportMetersUseCase @Inject constructor(
    private val meterRepository: MeterRepository
) {
    suspend operator fun invoke(csvContent: String): Result<Int> {
        if (csvContent.isBlank()) return Result.failure(IllegalArgumentException("CSV content is empty"))
        val lines = csvContent.lines().filter { it.isNotBlank() }
        if (lines.size < 2) return Result.failure(IllegalArgumentException("CSV must have a header and at least one data row"))
        return meterRepository.importMetersFromCsv(csvContent)
    }
}
