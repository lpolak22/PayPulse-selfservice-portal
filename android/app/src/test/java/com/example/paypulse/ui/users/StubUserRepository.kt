package com.example.paypulse.ui.users

import com.example.paypulse.domain.user.User
import com.example.paypulse.domain.user.UserDraft
import com.example.paypulse.domain.user.UserNotFoundException
import com.example.paypulse.domain.user.UserRepository
import com.example.paypulse.domain.user.UserRole
import com.example.paypulse.domain.user.UserStatus
import java.time.LocalDateTime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class StubUserRepository(vararg initialUsers: User) : UserRepository {

    private val stored = MutableStateFlow(initialUsers.toList())

    override val users: Flow<List<User>> = stored

    override suspend fun refresh() = Unit

    override suspend fun getUser(id: Long): User =
        stored.value.firstOrNull { it.id == id } ?: throw UserNotFoundException()

    override suspend fun createUser(draft: UserDraft): User = throw UnsupportedOperationException()

    override suspend fun updateUser(id: Long, draft: UserDraft, status: UserStatus): User =
        throw UnsupportedOperationException()

    override suspend fun deleteUser(id: Long) = throw UnsupportedOperationException()
}

fun testUser(id: Long, role: UserRole = UserRole.ADMIN): User = User(
    id = id,
    firstName = "Ana",
    lastName = "Horvat",
    email = "user$id@primjer.hr",
    phone = null,
    role = role,
    status = UserStatus.ACTIVE,
    createdAt = LocalDateTime.of(2026, 9, 1, 9, 0)
)
