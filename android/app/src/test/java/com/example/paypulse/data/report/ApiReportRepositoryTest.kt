package com.example.paypulse.data.report

import com.example.paypulse.core.report.ReportFilter
import com.example.paypulse.core.report.ReportPeriod
import com.example.paypulse.core.report.ReportType
import com.example.paypulse.data.remote.ErrorResponseParser
import com.example.paypulse.data.remote.createApiJson
import com.example.paypulse.data.remote.createRetrofit
import com.example.paypulse.domain.report.ReportError
import com.example.paypulse.domain.report.ReportResult
import kotlinx.coroutines.test.runTest
import okhttp3.HttpUrl
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.create
import java.io.IOException
import java.math.BigDecimal
import java.time.LocalDate

private class PagedReportServer : Interceptor {

    val urls = mutableListOf<HttpUrl>()
    val pages = mutableMapOf<Int, Pair<Int, String>>()
    val pagesAfter = mutableMapOf<Long, Pair<Int, String>>()
    var failure: IOException? = null

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        urls += request.url
        failure?.let { throw it }
        val (code, body) = if (request.url.encodedPath.endsWith("/transactions")) {
            pagesAfter.getValue(request.url.queryParameter("afterId")!!.toLong())
        } else {
            pages.getValue(request.url.queryParameter("page")!!.toInt())
        }
        return Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message("")
            .body(body.toResponseBody("application/json".toMediaType()))
            .build()
    }
}

class ApiReportRepositoryTest {

    private val server = PagedReportServer()
    private val json = createApiJson()
    private val repository = ApiReportRepository(
        createRetrofit("http://localhost/", json, OkHttpClient.Builder().addInterceptor(server).build()).create(),
        ErrorResponseParser(json)
    )
    private val period = ReportPeriod(LocalDate.parse("2026-11-02"), LocalDate.parse("2026-11-29"))
    private val filter = ReportFilter(ReportType.WEEKLY, period, merchantId = 7)

    private fun ids(range: LongRange): List<Long> = range.toList()

    private suspend fun resultFor(httpCode: Int, body: String): ReportResult {
        server.pages[0] = httpCode to body
        return repository.load(filter)
    }

    @Test
    fun severalPages_areLoadedWithTheCursorInOrderIntoOneReport() = runTest {
        server.pages[0] = 200 to reportJson(total = 250, transactionIds = ids(1L..100L))
        server.pagesAfter[100] = 200 to transactionPageJson(ids(101L..200L), nextAfterId = 200)
        server.pagesAfter[200] = 200 to transactionPageJson(ids(201L..250L), nextAfterId = null)

        val report = (repository.load(filter) as ReportResult.Success).report

        assertEquals(ids(1L..250L), report.transactions.map { it.id })
        assertEquals(BigDecimal("30.00"), report.totals.amounts.gross)
        assertEquals(
            listOf("/api/reports", "/api/reports/transactions", "/api/reports/transactions"),
            server.urls.map { it.encodedPath }
        )
        assertEquals(listOf(null, "100", "200"), server.urls.map { it.queryParameter("afterId") })
        assertTrue(server.urls.all { it.queryParameter("pageSize") == "100" })
    }

    @Test
    fun cursorPages_sendTheSameFilter() = runTest {
        server.pages[0] = 200 to reportJson(total = 101, transactionIds = ids(1L..100L))
        server.pagesAfter[100] = 200 to transactionPageJson(ids(101L..101L), nextAfterId = null)

        repository.load(filter.copy(outletIds = setOf(2, 1)))

        val url = server.urls.last()
        assertEquals("/api/reports/transactions", url.encodedPath)
        assertEquals("7", url.queryParameter("merchantId"))
        assertEquals(listOf("1", "2"), url.queryParameterValues("outletIds"))
        assertEquals("WEEKLY", url.queryParameter("type"))
        assertEquals("2026-11-02", url.queryParameter("from"))
        assertEquals("2026-11-29", url.queryParameter("to"))
    }

    @Test
    fun singlePage_makesOneRequest() = runTest {
        server.pages[0] = 200 to reportJson(total = 100, transactionIds = ids(1L..100L))

        val report = (repository.load(filter) as ReportResult.Success).report

        assertEquals(100, report.transactions.size)
        assertEquals(1, server.urls.size)
    }

    @Test
    fun emptyLaterPage_stopsLoading() = runTest {
        server.pages[0] = 200 to reportJson(total = 300, transactionIds = ids(1L..100L))
        server.pagesAfter[100] = 200 to transactionPageJson(emptyList(), nextAfterId = 100)

        val report = (repository.load(filter) as ReportResult.Success).report

        assertEquals(100, report.transactions.size)
        assertEquals(2, server.urls.size)
    }

    @Test
    fun filter_isSentAsQueryParameters() = runTest {
        server.pages[0] = 200 to reportJson(total = 1, transactionIds = ids(1L..1L))

        repository.load(filter.copy(outletIds = setOf(2, 1)))

        val url = server.urls.single()
        assertEquals("/api/reports", url.encodedPath)
        assertEquals("7", url.queryParameter("merchantId"))
        assertEquals(listOf("1", "2"), url.queryParameterValues("outletIds"))
        assertEquals("WEEKLY", url.queryParameter("type"))
        assertEquals("2026-11-02", url.queryParameter("from"))
        assertEquals("2026-11-29", url.queryParameter("to"))
    }

    @Test
    fun allOutlets_sendsNoOutletIdsAndGivesEmptyOutletList() = runTest {
        server.pages[0] = 200 to reportJson(total = 1, transactionIds = ids(1L..1L))

        val report = (repository.load(filter) as ReportResult.Success).report

        assertTrue(server.urls.single().queryParameterValues("outletIds").isEmpty())
        assertTrue(report.header.outlets.isEmpty())
    }

    @Test
    fun noData_returnsNoData() = runTest {
        assertEquals(ReportResult.NoData, resultFor(404, errorJson("NO_DATA")))
    }

    @Test
    fun backendErrorCodes_returnMatchingErrors() = runTest {
        assertEquals(ReportResult.Failed(ReportError.INVALID_PERIOD), resultFor(400, errorJson("INVALID_PERIOD")))
        assertEquals(ReportResult.Failed(ReportError.RANGE_TOO_LARGE), resultFor(400, errorJson("RANGE_TOO_LARGE")))
        assertEquals(ReportResult.Failed(ReportError.NOT_FOUND), resultFor(404, errorJson("NOT_FOUND")))
        assertEquals(ReportResult.Failed(ReportError.UNKNOWN), resultFor(400, errorJson("BAD_REQUEST")))
        assertEquals(ReportResult.Failed(ReportError.UNKNOWN), resultFor(500, ""))
    }

    @Test
    fun networkFailure_returnsNetworkError() = runTest {
        server.failure = IOException("offline")

        assertEquals(ReportResult.Failed(ReportError.NETWORK), repository.load(filter))
    }

    @Test
    fun malformedBody_returnsUnknownError() = runTest {
        assertEquals(ReportResult.Failed(ReportError.UNKNOWN), resultFor(200, """{"header":{}}"""))
    }

    @Test
    fun errorOnLaterPage_failsTheWholeReport() = runTest {
        server.pages[0] = 200 to reportJson(total = 150, transactionIds = ids(1L..100L))
        server.pagesAfter[100] = 404 to errorJson("NOT_FOUND")

        assertEquals(ReportResult.Failed(ReportError.NOT_FOUND), repository.load(filter))
    }
}
