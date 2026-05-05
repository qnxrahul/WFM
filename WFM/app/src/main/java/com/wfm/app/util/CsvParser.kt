package com.wfm.app.util

import com.wfm.app.domain.model.Meter
import java.io.BufferedReader
import java.io.StringReader
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CsvParser @Inject constructor() {

    data class MeterCsvRow(
        val serialNumber: String,
        val make: String,
        val type: String,
        val projectId: String
    )

    fun parse(csvContent: String): Result<List<MeterCsvRow>> {
        return try {
            val reader = BufferedReader(StringReader(csvContent))
            val header = reader.readLine()
                ?: return Result.failure(Exception("Empty CSV file"))

            val columns = header.split(",").map { it.trim().lowercase() }
            val serialIdx = columns.indexOf("serial_number")
            val makeIdx = columns.indexOf("make")
            val typeIdx = columns.indexOf("type")
            val projectIdx = columns.indexOf("project_id")

            if (serialIdx == -1 || makeIdx == -1 || typeIdx == -1 || projectIdx == -1) {
                return Result.failure(Exception("Required columns: serial_number, make, type, project_id"))
            }

            val rows = mutableListOf<MeterCsvRow>()
            var line = reader.readLine()
            while (line != null) {
                if (line.isNotBlank()) {
                    val parts = line.split(",").map { it.trim() }
                    if (parts.size > maxOf(serialIdx, makeIdx, typeIdx, projectIdx)) {
                        rows.add(
                            MeterCsvRow(
                                serialNumber = parts[serialIdx],
                                make = parts[makeIdx],
                                type = parts[typeIdx],
                                projectId = parts[projectIdx]
                            )
                        )
                    }
                }
                line = reader.readLine()
            }
            reader.close()
            Result.success(rows)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
