package com.example.paypulse.data.remote

import com.example.paypulse.data.remote.dto.ReportResponseDto
import com.example.paypulse.data.remote.dto.ReportTransactionPageDto
import retrofit2.http.GET
import retrofit2.http.Query

interface ReportApi {
    @GET("api/reports")
    suspend fun getReport(
        @Query("merchantId") merchantId: Long,
        @Query("outletIds") outletIds: List<Long>,
        @Query("type") type: String,
        @Query("from") from: String,
        @Query("to") to: String,
        @Query("page") page: Int,
        @Query("pageSize") pageSize: Int
    ): ReportResponseDto

    @GET("api/reports/transactions")
    suspend fun getReportTransactions(
        @Query("merchantId") merchantId: Long,
        @Query("outletIds") outletIds: List<Long>,
        @Query("type") type: String,
        @Query("from") from: String,
        @Query("to") to: String,
        @Query("afterId") afterId: Long,
        @Query("pageSize") pageSize: Int
    ): ReportTransactionPageDto
}
