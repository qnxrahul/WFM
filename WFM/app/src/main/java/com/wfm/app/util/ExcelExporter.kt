package com.wfm.app.util

import com.wfm.app.domain.model.ReportData
import org.apache.poi.ss.usermodel.CellStyle
import org.apache.poi.ss.usermodel.FillPatternType
import org.apache.poi.ss.usermodel.IndexedColors
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExcelExporter @Inject constructor() {

    fun export(reportData: ReportData, filePath: String): String {
        val workbook = XSSFWorkbook()

        // Summary Sheet
        val summarySheet = workbook.createSheet("Summary")
        val headerStyle = workbook.createCellStyle().apply {
            fillForegroundColor = IndexedColors.BLUE.index
            fillPattern = FillPatternType.SOLID_FOREGROUND
            val font = workbook.createFont()
            font.bold = true
            font.color = IndexedColors.WHITE.index
            setFont(font)
        }

        var rowIdx = 0
        val headerRow = summarySheet.createRow(rowIdx++)
        headerRow.createCell(0).apply { setCellValue("Metric"); cellStyle = headerStyle }
        headerRow.createCell(1).apply { setCellValue("Value"); cellStyle = headerStyle }

        summarySheet.createRow(rowIdx++).apply {
            createCell(0).setCellValue("Total Allocated")
            createCell(1).setCellValue(reportData.totalAllocated.toDouble())
        }
        summarySheet.createRow(rowIdx++).apply {
            createCell(0).setCellValue("Total Installed")
            createCell(1).setCellValue(reportData.totalInstalled.toDouble())
        }
        summarySheet.createRow(rowIdx++).apply {
            createCell(0).setCellValue("Total Pending")
            createCell(1).setCellValue(reportData.totalPending.toDouble())
        }
        summarySheet.createRow(rowIdx++).apply {
            createCell(0).setCellValue("Total Rejected")
            createCell(1).setCellValue(reportData.totalRejected.toDouble())
        }
        summarySheet.createRow(rowIdx++).apply {
            createCell(0).setCellValue("Completion %")
            createCell(1).setCellValue(reportData.completionPercentage.toDouble())
        }
        summarySheet.createRow(rowIdx++).apply {
            createCell(0).setCellValue("Rejection Rate %")
            createCell(1).setCellValue(reportData.rejectionRate.toDouble())
        }

        // Daily Installations Sheet
        val dailySheet = workbook.createSheet("Daily Installations")
        val dailyHeader = dailySheet.createRow(0)
        dailyHeader.createCell(0).apply { setCellValue("Date"); cellStyle = headerStyle }
        dailyHeader.createCell(1).apply { setCellValue("Count"); cellStyle = headerStyle }
        reportData.dailyInstallations.forEachIndexed { index, daily ->
            val row = dailySheet.createRow(index + 1)
            row.createCell(0).setCellValue(daily.date)
            row.createCell(1).setCellValue(daily.count.toDouble())
        }

        // Team Performance Sheet
        val teamSheet = workbook.createSheet("Team Performance")
        val teamHeader = teamSheet.createRow(0)
        listOf("User ID", "Name", "Assigned", "Completed", "Rejected", "Pending").forEachIndexed { idx, title ->
            teamHeader.createCell(idx).apply { setCellValue(title); cellStyle = headerStyle }
        }
        reportData.teamPerformance.forEachIndexed { index, perf ->
            val row = teamSheet.createRow(index + 1)
            row.createCell(0).setCellValue(perf.userId)
            row.createCell(1).setCellValue(perf.userName)
            row.createCell(2).setCellValue(perf.assigned.toDouble())
            row.createCell(3).setCellValue(perf.completed.toDouble())
            row.createCell(4).setCellValue(perf.rejected.toDouble())
            row.createCell(5).setCellValue(perf.pending.toDouble())
        }

        // Auto-size columns
        for (sheet in listOf(summarySheet, dailySheet, teamSheet)) {
            for (i in 0..5) {
                try { sheet.autoSizeColumn(i) } catch (_: Exception) { }
            }
        }

        val file = File(filePath)
        file.parentFile?.mkdirs()
        FileOutputStream(file).use { workbook.write(it) }
        workbook.close()

        return file.absolutePath
    }
}
