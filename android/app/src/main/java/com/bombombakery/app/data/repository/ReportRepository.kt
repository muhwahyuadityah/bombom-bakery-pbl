package com.bombombakery.app.data.repository

import com.bombombakery.app.core.network.ApiClient
import com.bombombakery.app.core.network.api.ReportExpenseApi
import com.bombombakery.app.core.util.safeApiCall
import com.bombombakery.app.data.model.CreateExpenseRequest
import com.bombombakery.app.data.model.ExpenseDto
import com.bombombakery.app.data.model.ReportSummaryResponse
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

    suspend fun downloadExcel(targetFile: File, from: String? = null, to: String? = null): Result<File> =
        safeApiCall {
            val body = api().exportExcel(from, to)
            body.byteStream().use { input ->
                targetFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            targetFile
        }
}
