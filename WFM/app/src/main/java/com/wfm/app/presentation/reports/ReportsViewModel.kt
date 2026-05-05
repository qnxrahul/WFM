package com.wfm.app.presentation.reports

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wfm.app.domain.model.ReportData
import com.wfm.app.domain.usecase.ExportReportUseCase
import com.wfm.app.domain.usecase.GenerateReportUseCase
import com.wfm.app.util.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

data class ReportsState(
    val zone: String = "",
    val division: String = "",
    val reportData: ReportData? = null,
    val exportPath: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ReportsViewModel @Inject constructor(
    private val generateReportUseCase: GenerateReportUseCase,
    private val exportReportUseCase: ExportReportUseCase,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _state = MutableStateFlow(ReportsState())
    val state: StateFlow<ReportsState> = _state.asStateFlow()

    fun onZoneChange(value: String) { _state.value = _state.value.copy(zone = value) }
    fun onDivisionChange(value: String) { _state.value = _state.value.copy(division = value) }

    fun generateReport() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            val startDate = DateUtils.daysAgo(30)
            val endDate = System.currentTimeMillis()

            val result = generateReportUseCase(
                startDate = startDate,
                endDate = endDate,
                zone = _state.value.zone.ifBlank { null },
                division = _state.value.division.ifBlank { null }
            )
            result.fold(
                onSuccess = { _state.value = _state.value.copy(reportData = it, isLoading = false) },
                onFailure = { _state.value = _state.value.copy(error = it.message, isLoading = false) }
            )
        }
    }

    fun exportToExcel() {
        val data = _state.value.reportData ?: return
        viewModelScope.launch {
            val dir = File(context.getExternalFilesDir(null), "reports")
            dir.mkdirs()
            val filePath = File(dir, "WFM_Report_${System.currentTimeMillis()}.xlsx").absolutePath
            val result = exportReportUseCase(data, filePath)
            result.fold(
                onSuccess = { _state.value = _state.value.copy(exportPath = it) },
                onFailure = { _state.value = _state.value.copy(error = it.message) }
            )
        }
    }
}
