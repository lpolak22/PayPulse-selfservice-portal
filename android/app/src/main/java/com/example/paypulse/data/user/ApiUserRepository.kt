package com.example.paypulse.data.user

import com.example.paypulse.data.remote.ErrorResponseParser
import com.example.paypulse.data.remote.UserApi
import com.example.paypulse.data.remote.UserApiContract
import com.example.paypulse.data.remote.dto.AppUserDto
import com.example.paypulse.data.remote.mapper.toCreateRequest
import com.example.paypulse.data.remote.mapper.toUpdateRequest
import com.example.paypulse.data.remote.mapper.toUser
import com.example.paypulse.domain.user.EmailAlreadyExistsException
import com.example.paypulse.domain.user.LastActiveAdminException
import com.example.paypulse.domain.user.SelfActionNotAllowedException
import com.example.paypulse.domain.user.User
import com.example.paypulse.domain.user.UserDraft
import com.example.paypulse.domain.user.UserManagementException
import com.example.paypulse.domain.user.UserNotFoundException
import com.example.paypulse.domain.user.UserRepository
import com.example.paypulse.domain.user.UserRequestFailedException
import com.example.paypulse.domain.user.UserStatus
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.update
import retrofit2.HttpException

class ApiUserRepository(
    private val userApi: UserApi,
    private val errorResponseParser: ErrorResponseParser
) : UserRepository {

    private val pageSize = UserApiContract.MAX_PAGE_SIZE
    private val cache = MutableStateFlow<List<User>?>(null)
    private val userOrder = compareBy<User>({ it.lastName }, { it.firstName }, { it.id })

    override val users: Flow<List<User>> = cache.filterNotNull()

    override suspend fun refresh() {
        cache.value = request { loadAllUsers() }
    }

    override suspend fun getUser(id: Long): User = request { userApi.getUser(id).toUser() }

    override suspend fun createUser(draft: UserDraft): User {
        val created = request { userApi.createUser(draft.toCreateRequest()).toUser() }
        refreshAfterChange { it + created }
        return created
    }

    override suspend fun updateUser(id: Long, draft: UserDraft, status: UserStatus): User {
        val updated = request { userApi.updateUser(id, draft.toUpdateRequest(status)).toUser() }
        refreshAfterChange { users -> users.map { if (it.id == id) updated else it } }
        return updated
    }

    override suspend fun deleteUser(id: Long) {
        request { userApi.deleteUser(id) }
        refreshAfterChange { users -> users.filterNot { it.id == id } }
    }

    private suspend fun refreshAfterChange(change: (List<User>) -> List<User>) {
        cache.update { users -> users?.let(change)?.sortedWith(userOrder) }
        cache.value = try {
            request { loadAllUsers() }
        } catch (exception: UserRequestFailedException) {
            cache.value
        }
    }

    private suspend fun loadAllUsers(): List<User> {
        val firstPage = userApi.getUsers(page = 0, pageSize = pageSize)
        val users = firstPage.items.toMutableList()
        for (page in 1 until pageCount(firstPage.total)) {
            val items = userApi.getUsers(page = page, pageSize = pageSize).items
            if (items.isEmpty()) break
            users += items
        }
        return users.map(AppUserDto::toUser)
    }

    private fun pageCount(total: Long): Int = ((total + pageSize - 1) / pageSize).toInt()

    private suspend fun <T> request(call: suspend () -> T): T = try {
        call()
    } catch (exception: CancellationException) {
        throw exception
    } catch (exception: HttpException) {
        throw exception.toUserManagementException()
    } catch (exception: Exception) {
        throw UserRequestFailedException(exception)
    }

    private fun HttpException.toUserManagementException(): UserManagementException =
        when (errorResponseParser.errorCode(this)) {
            UserApiContract.CODE_USER_EMAIL_EXISTS -> EmailAlreadyExistsException()
            UserApiContract.CODE_LAST_ADMIN -> LastActiveAdminException()
            UserApiContract.CODE_SELF_ACTION_NOT_ALLOWED -> SelfActionNotAllowedException()
            UserApiContract.CODE_NOT_FOUND -> UserNotFoundException()
            else -> UserRequestFailedException(this)
        }
}
