package com.example.paypulse.data.user

import com.example.paypulse.data.remote.ErrorResponseParser
import com.example.paypulse.data.remote.createApiJson
import com.example.paypulse.data.remote.createRetrofit
import com.example.paypulse.domain.user.EmailAlreadyExistsException
import com.example.paypulse.domain.user.LastActiveAdminException
import com.example.paypulse.domain.user.SelfActionNotAllowedException
import com.example.paypulse.domain.user.UserDraft
import com.example.paypulse.domain.user.UserNotFoundException
import com.example.paypulse.domain.user.UserRequestFailedException
import com.example.paypulse.domain.user.UserRole
import com.example.paypulse.domain.user.UserStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.HttpUrl
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.RequestBody
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import retrofit2.create
import java.io.IOException
import java.time.LocalDateTime

private class QueuedUserServer : Interceptor {

    class RecordedRequest(val method: String, val url: HttpUrl, val body: String?)

    private val responses = ArrayDeque<Pair<Int, String>?>()
    val requests = mutableListOf<RecordedRequest>()

    fun enqueue(code: Int, body: String = "") = responses.addLast(code to body)

    fun enqueueNetworkFailure() = responses.addLast(null)

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        requests += RecordedRequest(request.method, request.url, request.body?.let { readBody(it) })
        val (code, body) = responses.removeFirst() ?: throw IOException("offline")
        return Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message("")
            .body(body.toResponseBody("application/json".toMediaType()))
            .build()
    }

    private fun readBody(body: RequestBody): String = Buffer().also { body.writeTo(it) }.readUtf8()
}

class ApiUserRepositoryTest {

    private val server = QueuedUserServer()
    private val json = createApiJson()
    private val repository = ApiUserRepository(
        createRetrofit("http://localhost/", json, OkHttpClient.Builder().addInterceptor(server).build()).create(),
        ErrorResponseParser(json)
    )
    private val draft = UserDraft("Ivan", "Babić", "ivan.babic@primjer.hr", "+385987654321", UserRole.USER)

    private fun requestJson(index: Int): JsonObject =
        json.parseToJsonElement(server.requests[index].body!!).jsonObject

    private suspend fun loadedIds(): List<Long> = repository.users.first().map { it.id }

    private suspend fun preload(vararg users: String) {
        server.enqueue(200, pageJson(users.toList(), total = users.size.toLong()))
        repository.refresh()
    }

    private suspend inline fun <reified T : Throwable> assertThrowsSuspend(block: suspend () -> Unit): T {
        try {
            block()
        } catch (exception: Throwable) {
            if (exception is T) return exception
            fail("Expected ${T::class.simpleName} but got ${exception::class.simpleName}")
        }
        fail("Expected ${T::class.simpleName} but nothing was thrown")
        throw AssertionError()
    }

    @Test
    fun refresh_singlePage_emitsMappedUsers() = runTest {
        preload(userJson(7, "Ana", "Horvat", role = "ADMIN", status = "PENDING_ACTIVATION", phone = "+385911234567"))

        val user = repository.users.first().single()

        assertEquals(7L, user.id)
        assertEquals("Ana Horvat", user.fullName)
        assertEquals("user7@primjer.hr", user.email)
        assertEquals("+385911234567", user.phone)
        assertEquals(UserRole.ADMIN, user.role)
        assertEquals(UserStatus.PENDING_ACTIVATION, user.status)
        assertEquals(LocalDateTime.parse("2026-12-01T10:15:30.123456"), user.createdAt)
        assertEquals("Zagreb Retail Group", user.organisationName)
    }

    @Test
    fun refresh_severalPages_loadsAllPagesInOrder() = runTest {
        server.enqueue(200, pageJson((1L..100L).map { userJson(it) }, total = 250))
        server.enqueue(200, pageJson((101L..200L).map { userJson(it) }, total = 250, page = 1))
        server.enqueue(200, pageJson((201L..250L).map { userJson(it) }, total = 250, page = 2))

        repository.refresh()

        assertEquals((1L..250L).toList(), loadedIds())
        assertEquals(listOf("0", "1", "2"), server.requests.map { it.url.queryParameter("page") })
    }

    @Test
    fun refresh_emptyLaterPage_stopsLoading() = runTest {
        server.enqueue(200, pageJson((1L..100L).map { userJson(it) }, total = 300))
        server.enqueue(200, pageJson(emptyList(), total = 300, page = 1))

        repository.refresh()

        assertEquals(100, loadedIds().size)
        assertEquals(2, server.requests.size)
    }

    @Test
    fun refresh_requestsMaxPageSize() = runTest {
        preload(userJson(1))

        val request = server.requests.single()
        assertEquals("GET", request.method)
        assertEquals("/api/users", request.url.encodedPath)
        assertEquals("100", request.url.queryParameter("pageSize"))
    }

    @Test
    fun createUser_postsDraftAndReturnsPendingUser() = runTest {
        server.enqueue(201, userJson(9, "Ivan", "Babić", status = "PENDING_ACTIVATION"))
        server.enqueue(200, pageJson(listOf(userJson(9, "Ivan", "Babić", status = "PENDING_ACTIVATION")), total = 1))

        val created = repository.createUser(draft)

        assertEquals(UserStatus.PENDING_ACTIVATION, created.status)
        assertEquals("POST", server.requests[0].method)
        assertEquals("/api/users", server.requests[0].url.encodedPath)
        val body = requestJson(0)
        assertEquals("Ivan", body.getValue("firstName").jsonPrimitive.content)
        assertEquals("Babić", body.getValue("lastName").jsonPrimitive.content)
        assertEquals("ivan.babic@primjer.hr", body.getValue("email").jsonPrimitive.content)
        assertEquals("+385987654321", body.getValue("phone").jsonPrimitive.content)
        assertEquals("USER", body.getValue("role").jsonPrimitive.content)
    }

    @Test
    fun createUser_refreshesUsers() = runTest {
        preload(userJson(1, "Ana", "Horvat"))
        server.enqueue(201, userJson(9, "Ivan", "Babić", status = "PENDING_ACTIVATION"))
        server.enqueue(200, pageJson(listOf(userJson(9, "Ivan", "Babić"), userJson(1, "Ana", "Horvat")), total = 2))

        repository.createUser(draft)

        assertEquals("GET", server.requests.last().method)
        assertEquals(listOf(9L, 1L), loadedIds())
    }

    @Test
    fun updateUser_patchesFieldsAndStatus() = runTest {
        server.enqueue(200, userJson(5, "Ivan", "Babić", role = "ADMIN"))
        server.enqueue(200, pageJson(listOf(userJson(5, "Ivan", "Babić", role = "ADMIN")), total = 1))

        val updated = repository.updateUser(5, draft.copy(role = UserRole.ADMIN), UserStatus.ACTIVE)

        assertEquals(UserRole.ADMIN, updated.role)
        assertEquals("PATCH", server.requests[0].method)
        assertEquals("/api/users/5", server.requests[0].url.encodedPath)
        val body = requestJson(0)
        assertEquals("ivan.babic@primjer.hr", body.getValue("email").jsonPrimitive.content)
        assertEquals("ADMIN", body.getValue("role").jsonPrimitive.content)
        assertEquals("ACTIVE", body.getValue("status").jsonPrimitive.content)
    }

    @Test
    fun updateUser_deactivate_sendsInactiveStatus() = runTest {
        preload(userJson(5))
        server.enqueue(200, userJson(5, status = "INACTIVE"))
        server.enqueue(200, pageJson(listOf(userJson(5, status = "INACTIVE")), total = 1))

        val updated = repository.updateUser(5, draft, UserStatus.INACTIVE)

        assertEquals("INACTIVE", requestJson(1).getValue("status").jsonPrimitive.content)
        assertEquals(UserStatus.INACTIVE, updated.status)
        assertEquals(UserStatus.INACTIVE, repository.users.first().single().status)
    }

    @Test
    fun updateUser_emptiedPhone_sendsEmptyPhone() = runTest {
        server.enqueue(200, userJson(5))
        server.enqueue(200, pageJson(listOf(userJson(5)), total = 1))

        repository.updateUser(5, draft.copy(phone = null), UserStatus.ACTIVE)

        assertEquals("", requestJson(0).getValue("phone").jsonPrimitive.content)
    }

    @Test
    fun updateUser_refreshesUsers() = runTest {
        preload(userJson(5, "Ivan", "Babić"))
        server.enqueue(200, userJson(5, "Ivo", "Babić"))
        server.enqueue(200, pageJson(listOf(userJson(5, "Ivo", "Babić")), total = 1))

        repository.updateUser(5, draft.copy(firstName = "Ivo"), UserStatus.ACTIVE)

        assertEquals(3, server.requests.size)
        assertEquals("GET", server.requests.last().method)
        assertEquals("Ivo Babić", repository.users.first().single().fullName)
    }

    @Test
    fun deleteUser_sendsDeleteAndRemovesUserFromList() = runTest {
        preload(userJson(1, "Ana", "Horvat"), userJson(5, "Ivan", "Babić"))
        server.enqueue(204)
        server.enqueue(200, pageJson(listOf(userJson(1, "Ana", "Horvat")), total = 1))

        repository.deleteUser(5)

        assertEquals("DELETE", server.requests[1].method)
        assertEquals("/api/users/5", server.requests[1].url.encodedPath)
        assertEquals(listOf(1L), loadedIds())
    }

    @Test
    fun getUser_returnsUser() = runTest {
        server.enqueue(200, userJson(5, "Ivan", "Babić"))

        val user = repository.getUser(5)

        assertEquals("Ivan Babić", user.fullName)
        assertEquals("/api/users/5", server.requests.single().url.encodedPath)
    }

    @Test
    fun createUser_emailExists_throwsEmailAlreadyExists() = runTest {
        server.enqueue(409, errorJson("USER_EMAIL_EXISTS"))

        assertThrowsSuspend<EmailAlreadyExistsException> { repository.createUser(draft) }
        assertEquals(1, server.requests.size)
    }

    @Test
    fun updateUser_emailExists_throwsEmailAlreadyExists() = runTest {
        server.enqueue(409, errorJson("USER_EMAIL_EXISTS"))

        assertThrowsSuspend<EmailAlreadyExistsException> { repository.updateUser(5, draft, UserStatus.ACTIVE) }
    }

    @Test
    fun updateUser_lastAdmin_throwsLastActiveAdmin() = runTest {
        server.enqueue(409, errorJson("LAST_ADMIN"))

        assertThrowsSuspend<LastActiveAdminException> { repository.updateUser(5, draft, UserStatus.INACTIVE) }
    }

    @Test
    fun deleteUser_lastAdmin_throwsLastActiveAdmin() = runTest {
        server.enqueue(409, errorJson("LAST_ADMIN"))

        assertThrowsSuspend<LastActiveAdminException> { repository.deleteUser(5) }
    }

    @Test
    fun updateUser_selfAction_throwsSelfActionNotAllowed() = runTest {
        server.enqueue(409, errorJson("SELF_ACTION_NOT_ALLOWED"))

        assertThrowsSuspend<SelfActionNotAllowedException> { repository.updateUser(5, draft, UserStatus.INACTIVE) }
    }

    @Test
    fun deleteUser_selfAction_throwsSelfActionNotAllowed() = runTest {
        server.enqueue(409, errorJson("SELF_ACTION_NOT_ALLOWED"))

        assertThrowsSuspend<SelfActionNotAllowedException> { repository.deleteUser(5) }
    }

    @Test
    fun getUser_notFound_throwsUserNotFound() = runTest {
        server.enqueue(404, errorJson("NOT_FOUND"))

        assertThrowsSuspend<UserNotFoundException> { repository.getUser(5) }
    }

    @Test
    fun deleteUser_notFound_throwsUserNotFound() = runTest {
        server.enqueue(404, errorJson("NOT_FOUND"))

        assertThrowsSuspend<UserNotFoundException> { repository.deleteUser(5) }
    }

    @Test
    fun updateUser_pendingToActiveConflict_throwsRequestFailed() = runTest {
        server.enqueue(409, errorJson("CONFLICT"))

        assertThrowsSuspend<UserRequestFailedException> { repository.updateUser(5, draft, UserStatus.ACTIVE) }
    }

    @Test
    fun serverError_throwsRequestFailed() = runTest {
        server.enqueue(500, errorJson("INTERNAL_ERROR"))

        assertThrowsSuspend<UserRequestFailedException> { repository.refresh() }
    }

    @Test
    fun unknownStatus_throwsRequestFailed() = runTest {
        server.enqueue(200, userJson(5, status = "ARCHIVED"))

        assertThrowsSuspend<UserRequestFailedException> { repository.getUser(5) }
    }

    @Test
    fun networkError_throwsRequestFailed() = runTest {
        server.enqueueNetworkFailure()

        val exception = assertThrowsSuspend<UserRequestFailedException> { repository.getUser(5) }

        assertTrue(exception.cause is IOException)
    }

    @Test
    fun refresh_networkError_keepsPreviousList() = runTest {
        preload(userJson(1), userJson(2))
        server.enqueueNetworkFailure()

        assertThrowsSuspend<UserRequestFailedException> { repository.refresh() }

        assertEquals(listOf(1L, 2L), loadedIds())
    }

    @Test
    fun changeSucceedsButRefreshFails_keepsLocalChange() = runTest {
        preload(userJson(1, "Ana", "Horvat"))
        server.enqueue(201, userJson(9, "Ivan", "Babić", status = "PENDING_ACTIVATION"))
        server.enqueueNetworkFailure()

        val created = repository.createUser(draft)

        assertEquals(9L, created.id)
        assertEquals(listOf(9L, 1L), loadedIds())
    }
}

private fun userJson(
    id: Long,
    firstName: String = "Test",
    lastName: String = "User%03d".format(id),
    role: String = "USER",
    status: String = "ACTIVE",
    phone: String? = null
): String = """
    {"id":$id,"firstName":"$firstName","lastName":"$lastName","email":"user$id@primjer.hr",
    "phone":${phone?.let { "\"$it\"" } ?: "null"},"role":"$role","status":"$status","active":true,
    "organisationId":1,"organisationName":"Zagreb Retail Group",
    "createdAt":"2026-12-01T10:15:30.123456","updatedAt":"2026-12-01T10:15:30.123456"}
""".trimIndent()

private fun pageJson(users: List<String>, total: Long, page: Int = 0): String =
    """{"items":[${users.joinToString(",")}],"page":$page,"pageSize":100,"total":$total}"""

private fun errorJson(code: String): String = """{"code":"$code","message":"Error","fieldErrors":[]}"""
