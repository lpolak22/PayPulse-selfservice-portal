package com.example.paypulse.data.report

import com.example.paypulse.core.report.ReportFilter
import com.example.paypulse.data.remote.ErrorResponseParser
import com.example.paypulse.data.remote.ReportApi
import com.example.paypulse.data.remote.ReportApiContract
import com.example.paypulse.data.remote.dto.ReportResponseDto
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
        val firstPage = fetch(filter, 0)
        val transactions = firstPage.transactions.items + remainingTransactions(filter, firstPage.transactions.total)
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

    private suspend fun remainingTransactions(filter: ReportFilter, total: Long): List<TransactionDto> {
        val transactions = mutableListOf<TransactionDto>()
        for (page in 1 until pageCount(total)) {
            val items = fetch(filter, page).transactions.items
            if (items.isEmpty()) break
            transactions += items
        }
        return transactions
    }

    private fun pageCount(total: Long): Int = ((total + pageSize - 1) / pageSize).toInt()

    private suspend fun fetch(filter: ReportFilter, page: Int): ReportResponseDto = reportApi.getReport(
        merchantId = filter.merchantId,
        outletIds = filter.outletIds.sorted(),
        type = filter.type.name,
        from = filter.period.from.toString(),
        to = filter.period.to.toString(),
        page = page,
        pageSize = pageSize
    )

    private fun HttpException.toReportResult(): ReportResult {
        val code = errorResponseParser.errorCode(this)
        return if (code == ReportApiContract.CODE_NO_DATA) ReportResult.NoData else ReportResult.Failed(reportErrorFrom(code))
    }
}
