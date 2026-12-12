package com.bombombakery.app.data.repository

import com.bombombakery.app.core.network.ApiClient
import com.bombombakery.app.core.network.api.ReportExpenseApi
import com.bombombakery.app.core.util.safeApiCall
import com.bombombakery.app.data.model.AuditLogDto
import com.bombombakery.app.data.model.CreateExpenseRequest
import com.bombombakery.app.data.model.ExpenseDto
import com.bombombakery.app.data.model.ReportSummaryResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class ReportRepository(private val apiClient: ApiClient) {
    private fun api(): ReportExpenseApi = apiClient.service(ReportExpenseApi::class.java)

    suspend fun getExpenses(from: String? = null, to: String? = null): Result<List<ExpenseDto>> = safeApiCall {
        api().getExpenses(from, to).data
    }

    suspend fun createExpense(request: CreateExpenseRequest): Result<ExpenseDto> = safeApiCall {
        api().createExpense(request).data
    }

    suspend fun getSummary(from: String? = null, to: String? = null): Result<ReportSummaryResponse> =
        safeApiCall {
            api().getReportSummary(from, to)
        }

    suspend fun getAuditLogs(): Result<List<AuditLogDto>> = safeApiCall {
        api().getAuditLogs().data
    }

    suspend fun downloadExcel(targetFile: File, from: String? = null, to: String? = null): Result<File> =
        safeApiCall {
            withContext(Dispatchers.IO) {
                targetFile.parentFile?.mkdirs()
                val tempFile = File(targetFile.parentFile, "${targetFile.name}.tmp")
                try {
                    val body = api().exportExcel(from, to)
                    val copiedBytes = body.use { responseBody ->
                        responseBody.byteStream().use { input ->
                            tempFile.outputStream().use { output ->
                                input.copyTo(output)
                            }
                        }
                    }
                    check(copiedBytes > 0L) { "File laporan Excel kosong." }
                    if (targetFile.exists()) targetFile.delete()
                    check(tempFile.renameTo(targetFile)) { "Gagal menyimpan file laporan Excel." }
                    targetFile
                } finally {
                    if (tempFile.exists()) tempFile.delete()
                }
            }
        }
}
