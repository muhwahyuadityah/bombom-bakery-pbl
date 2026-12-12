package com.bombombakery.app.core.network.api

import com.bombombakery.app.data.model.AuditLogDto
import com.bombombakery.app.data.model.CreateExpenseRequest
import com.bombombakery.app.data.model.DataWrapper
import com.bombombakery.app.data.model.ExpenseDto
import com.bombombakery.app.data.model.ReportSummaryResponse
import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.Streaming

interface ReportExpenseApi {
    @GET("expenses")
    suspend fun getExpenses(
        @Query("from") from: String? = null,
        @Query("to") to: String? = null,
    ): DataWrapper<List<ExpenseDto>>

    @POST("expenses")
    suspend fun createExpense(@Body request: CreateExpenseRequest): DataWrapper<ExpenseDto>

    @GET("reports/summary")
    suspend fun getReportSummary(
        @Query("from") from: String? = null,
        @Query("to") to: String? = null,
    ): ReportSummaryResponse

    @Streaming
    @GET("reports/export")
    suspend fun exportExcel(
        @Query("from") from: String? = null,
        @Query("to") to: String? = null,
    ): ResponseBody

    @GET("audit-logs")
    suspend fun getAuditLogs(): DataWrapper<List<AuditLogDto>>
}
