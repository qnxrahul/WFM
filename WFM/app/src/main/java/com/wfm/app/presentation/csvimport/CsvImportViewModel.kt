package com.wfm.app.presentation.csvimport

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wfm.app.domain.usecase.ImportMetersUseCase
import com.wfm.app.util.CsvParser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.InputStreamReader
import javax.inject.Inject

data class CsvImportState(
    val fileName: String? = null,
    val csvContent: String = "",
    val previewRows: List<CsvParser.MeterCsvRow> = emptyList(),
    val isImporting: Boolean = false,
    val message: String? = null,
    val isError: Boolean = false
)

@HiltViewModel
class CsvImportViewModel @Inject constructor(
    private val importMetersUseCase: ImportMetersUseCase,
    private val csvParser: CsvParser
) : ViewModel() {

    private val _state = MutableStateFlow(CsvImportState())
    val state: StateFlow<CsvImportState> = _state.asStateFlow()

    fun onFileSelected(context: Context, uri: Uri) {
        viewModelScope.launch {
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                val reader = BufferedReader(InputStreamReader(inputStream))
                val content = reader.readText()
                reader.close()

                val result = csvParser.parse(content)
                result.fold(
                    onSuccess = { rows ->
                        _state.value = _state.value.copy(
                            fileName = uri.lastPathSegment ?: "file.csv",
                            csvContent = content,
                            previewRows = rows,
                            message = null
                        )
                    },
                    onFailure = { e ->
                        _state.value = _state.value.copy(message = e.message, isError = true)
                    }
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(message = "Failed to read file: ${e.message}", isError = true)
            }
        }
    }

    fun confirmImport() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isImporting = true, message = null)
            val result = importMetersUseCase(_state.value.csvContent)
            result.fold(
                onSuccess = { count ->
                    _state.value = _state.value.copy(
                        isImporting = false,
                        message = "Successfully imported $count meters",
                        isError = false,
                        previewRows = emptyList()
                    )
                },
                onFailure = { e ->
                    _state.value = _state.value.copy(
                        isImporting = false,
                        message = e.message ?: "Import failed",
                        isError = true
                    )
                }
            )
        }
    }
}
