package com.example.paypulse.data.report

import com.example.paypulse.core.report.ReportFilter
import com.example.paypulse.data.remote.ErrorResponseParser
import com.example.paypulse.data.remote.ReportApi
import com.example.paypulse.data.remote.ReportApiContract
import com.example.paypulse.data.remote.dto.ReportResponseDto
import com.example.paypulse.data.remote.dto.ReportTransactionPageDto
import com.example.paypulse.data.remote.dto.TransactionDto
import com.example.paypulse.data.remote.mapper.reportErrorFrom
import com.example.paypulse.data.remote.mapper.toReport
import com.example.paypulse.domain.report.ReportError
import com.example.paypulse.domain.report.ReportRepository
import com.example.paypulse.domain.report.ReportResult
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

class ApiReportRepository(
    private val reportApi: ReportApi,
    private val errorResponseParser: ErrorResponseParser
) : ReportRepository {

    private val pageSize = ReportApiContract.MAX_PAGE_SIZE

    override suspend fun load(filter: ReportFilter): ReportResult = try {
        val firstPage = fetch(filter)
        val firstItems = firstPage.transactions.items
        val transactions = if (firstPage.transactions.total > firstItems.size) {
            firstItems + remainingTransactions(filter, firstItems.lastOrNull()?.id)
        } else {
            firstItems
        }
        ReportResult.Success(firstPage.toReport(filter, transactions))
    } catch (exception: CancellationException) {
        throw exception
    } catch (exception: IOException) {
        ReportResult.Failed(ReportError.NETWORK)
    } catch (exception: HttpException) {
        exception.toReportResult()
    } catch (exception: Exception) {
        ReportResult.Failed(ReportError.UNKNOWN)
    }

    private suspend fun remainingTransactions(filter: ReportFilter, firstAfterId: Long?): List<TransactionDto> {
        val transactions = mutableListOf<TransactionDto>()
        var afterId = firstAfterId
        while (afterId != null) {
            val page = fetchAfter(filter, afterId)
            transactions += page.items
            afterId = page.nextAfterId?.takeIf { page.items.isNotEmpty() && it != afterId }
        }
        return transactions
    }

    private suspend fun fetch(filter: ReportFilter): ReportResponseDto = reportApi.getReport(
        merchantId = filter.merchantId,
        outletIds = filter.outletIds.sorted(),
        type = filter.type.name,
        from = filter.period.from.toString(),
        to = filter.period.to.toString(),
        page = 0,
        pageSize = pageSize
    )

    private suspend fun fetchAfter(filter: ReportFilter, afterId: Long): ReportTransactionPageDto =
        reportApi.getReportTransactions(
            merchantId = filter.merchantId,
            outletIds = filter.outletIds.sorted(),
            type = filter.type.name,
            from = filter.period.from.toString(),
            to = filter.period.to.toString(),
            afterId = afterId,
            pageSize = pageSize
        )

    private fun HttpException.toReportResult(): ReportResult {
        val code = errorResponseParser.errorCode(this)
        return if (code == ReportApiContract.CODE_NO_DATA) ReportResult.NoData else ReportResult.Failed(reportErrorFrom(code))
    }
}
