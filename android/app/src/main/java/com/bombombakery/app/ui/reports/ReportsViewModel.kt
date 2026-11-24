package com.bombombakery.app.ui.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bombombakery.app.core.util.Formatters
import com.bombombakery.app.core.util.UiState
import com.bombombakery.app.data.model.CreateExpenseRequest
import com.bombombakery.app.data.model.ExpenseDto
import com.bombombakery.app.data.model.ReportSummaryResponse
import com.bombombakery.app.data.repository.ReportRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate

data class ReportsScreenData(
    val summary: ReportSummaryResponse?,
    val expenses: List<ExpenseDto>,
)

class ReportsViewModel(
    private val repo: ReportRepository,
    private val isSuperadmin: Boolean,
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<ReportsScreenData>>(UiState.Loading)
    val state: StateFlow<UiState<ReportsScreenData>> = _state

    private val _feedback = MutableStateFlow<String?>(null)
    val feedback: StateFlow<String?> = _feedback

    private val _exportedFile = MutableStateFlow<File?>(null)
    val exportedFile: StateFlow<File?> = _exportedFile

    var currentFrom: String = LocalDate.now().minusDays(6).toString()
        private set
    var currentTo: String = LocalDate.now().toString()
        private set

    fun setDaysRange(daysBack: Long) {
        val today = LocalDate.now()
        currentFrom = today.minusDays(daysBack).toString()
        currentTo = today.toString()
        load()
    }

    fun load() {
        _state.value = UiState.Loading
        viewModelScope.launch {
            val expensesDef = async { repo.getExpenses(currentFrom, currentTo) }
            val summaryDef = if (isSuperadmin) {
                async { repo.getSummary(currentFrom, currentTo) }
            } else {
                null
            }

            val expenses = expensesDef.await().getOrElse {
                _state.value = UiState.Error(Formatters.parseError(it))
                return@launch
            }
            val summary = summaryDef?.await()?.getOrElse {
                _state.value = UiState.Error(Formatters.parseError(it))
                return@launch
            }

            _state.value = UiState.Success(ReportsScreenData(summary, expenses))
        }
    }

    fun createExpense(category: String, description: String, amount: Int, date: String) {
        viewModelScope.launch {
            repo.createExpense(CreateExpenseRequest(category, description, amount, date))
                .onSuccess {
                    _feedback.value = "Pengeluaran dicatat."
                    load()
                }
                .onFailure { _feedback.value = Formatters.parseError(it) }
        }
    }

    fun exportExcel(cacheExportDir: File) {
        if (!isSuperadmin) return
        viewModelScope.launch {
            cacheExportDir.mkdirs()
            val file = File(cacheExportDir, "laporan-bombom-${currentFrom}-sd-${currentTo}.xlsx")
            repo.downloadExcel(file, currentFrom, currentTo)
                .onSuccess { _exportedFile.value = it }
                .onFailure { _feedback.value = Formatters.parseError(it) }
        }
    }

    fun clearFeedback() {
        _feedback.value = null
    }

    fun clearExportedFile() {
        _exportedFile.value = null
    }
}
