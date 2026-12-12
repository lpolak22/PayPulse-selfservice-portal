package com.example.paypulse.data.transaction

import com.example.paypulse.data.activation.CannedResponseInterceptor
import com.example.paypulse.data.remote.createApiJson
import com.example.paypulse.data.remote.createRetrofit
import com.example.paypulse.domain.dashboard.DateRange
import com.example.paypulse.domain.transaction.OutletFilter
import com.example.paypulse.domain.transaction.TransactionFilters
import com.example.paypulse.domain.transaction.TransactionQuery
import com.example.paypulse.domain.transaction.TransactionSort
import kotlinx.coroutines.test.runTest
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import retrofit2.create
import java.time.LocalDate

private const val NO_TRANSACTIONS = """{"items":[],"page":0,"pageSize":20,"total":0}"""

class ApiTransactionRepositoryTest {

    private val server = CannedResponseInterceptor()
    private val urls = mutableListOf<HttpUrl>()
    private val client = OkHttpClient.Builder()
        .addInterceptor { chain -> urls += chain.request().url; chain.proceed(chain.request()) }
        .addInterceptor(server)
        .build()
    private val repository = ApiTransactionRepository(
        createRetrofit("http://localhost/", createApiJson(), client).create()
    )
    private val week = DateRange(LocalDate.of(2026, 12, 5), LocalDate.of(2026, 12, 11))

    @Before
    fun respondWithNoTransactions() {
        server.respond(200, NO_TRANSACTIONS)
    }

    private fun query(outlet: OutletFilter?) =
        TransactionQuery(filters = TransactionFilters(week, outlet = outlet), sort = TransactionSort.DEFAULT, page = 0)

    @Test
    fun outletFilter_isSentAsOutletId() = runTest {
        repository.search(query(OutletFilter(id = 11, name = "PM Ilica 12")))

        val url = urls.single()
        assertEquals("/api/transactions", url.encodedPath)
        assertEquals("11", url.queryParameter("outletId"))
        assertNull(url.queryParameter("outletName"))
    }

    @Test
    fun noOutletFilter_sendsNoOutletId() = runTest {
        repository.search(query(outlet = null))

        assertNull(urls.single().queryParameter("outletId"))
    }
}
