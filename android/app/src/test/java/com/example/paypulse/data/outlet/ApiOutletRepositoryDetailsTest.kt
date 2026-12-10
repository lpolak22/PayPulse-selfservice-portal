package com.example.paypulse.data.outlet

import com.example.paypulse.data.activation.CannedResponseInterceptor
import com.example.paypulse.data.remote.createApiJson
import com.example.paypulse.data.remote.createRetrofit
import com.example.paypulse.domain.outlet.OutletDetails
import com.example.paypulse.domain.outlet.OutletDetailsResult
import com.example.paypulse.domain.outlet.OutletError
import com.example.paypulse.domain.outlet.OutletMerchant
import com.example.paypulse.domain.outlet.OutletStatus
import com.example.paypulse.domain.terminal.Terminal
import com.example.paypulse.domain.terminal.TerminalStatus
import kotlinx.coroutines.test.runTest
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.create

private const val FULL_DETAILS = """
    {"id":11,"outletId":"PM-0001","name":"PM Ilica 12","address":"Ilica 12","city":"Zagreb","postalCode":"10000",
    "country":"Hrvatska","phone":"+385 1 234 5678","email":"ilica@kvadrat.example","status":"ACTIVE",
    "merchant":{"id":7,"name":"Trgovina Kvadrat d.o.o."},
    "terminals":[{"id":21,"terminalId":"TK000101","type":"POS","status":"ACTIVE"},
    {"id":22,"terminalId":"TK000102","type":"SoftPOS","status":"blocked"}]}
"""

private const val NO_TERMINALS = """
    {"id":11,"name":"PM Ilica 12","merchant":{"id":7,"name":"Trgovina Kvadrat d.o.o."}}
"""

class ApiOutletRepositoryDetailsTest {

    private val server = CannedResponseInterceptor()
    private val urls = mutableListOf<HttpUrl>()
    private val client = OkHttpClient.Builder()
        .addInterceptor { chain -> urls += chain.request().url; chain.proceed(chain.request()) }
        .addInterceptor(server)
        .build()
    private val repository = ApiOutletRepository(
        createRetrofit("http://localhost/", createApiJson(), client).create()
    )

    private suspend fun detailsOf(json: String): OutletDetails {
        server.respond(200, json)
        return (repository.details(11) as OutletDetailsResult.Success).details
    }

    private fun terminal(id: Long, terminalId: String, type: String, status: TerminalStatus, rawStatus: String) =
        Terminal(id, terminalId, type, status, rawStatus, "PM Ilica 12", "Trgovina Kvadrat d.o.o.")

    @Test
    fun details_requestsOutletById() = runTest {
        server.respond(200, FULL_DETAILS)
        repository.details(11)

        assertEquals("/api/outlets/11", urls.single().encodedPath)
    }

    @Test
    fun response_isMappedToOutletDetails() = runTest {
        val expected = OutletDetails(
            id = 11,
            outletId = "PM-0001",
            name = "PM Ilica 12",
            address = "Ilica 12",
            city = "Zagreb",
            postalCode = "10000",
            country = "Hrvatska",
            phone = "+385 1 234 5678",
            email = "ilica@kvadrat.example",
            status = OutletStatus.ACTIVE,
            merchant = OutletMerchant(id = 7, name = "Trgovina Kvadrat d.o.o."),
            terminals = listOf(
                terminal(21, "TK000101", "POS", TerminalStatus.ACTIVE, "ACTIVE"),
                terminal(22, "TK000102", "SoftPOS", TerminalStatus.BLOCKED, "blocked")
            )
        )
        assertEquals(expected, detailsOf(FULL_DETAILS))
    }

    @Test
    fun missingTerminals_areAnEmptyList() = runTest {
        assertEquals(emptyList<Terminal>(), detailsOf(NO_TERMINALS).terminals)
    }

    @Test
    fun notFound_isOutletNotFoundError() = runTest {
        server.respond(404, """{"code":"NOT_FOUND","message":"x"}""")

        assertEquals(OutletDetailsResult.Failure(OutletError.OUTLET_NOT_FOUND), repository.details(11))
    }
}
