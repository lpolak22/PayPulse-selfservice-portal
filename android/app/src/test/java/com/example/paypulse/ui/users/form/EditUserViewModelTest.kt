package com.example.paypulse.ui.users.form

import com.example.paypulse.MainDispatcherRule
import com.example.paypulse.ui.users.StubUserRepository
import com.example.paypulse.ui.users.testUser
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

private const val LOGGED_IN_USER_ID = 1L
private const val OTHER_USER_ID = 5L

@OptIn(ExperimentalCoroutinesApi::class)
class EditUserViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = StubUserRepository(testUser(LOGGED_IN_USER_ID), testUser(OTHER_USER_ID))

    private fun TestScope.openedViewModel(userId: Long): EditUserViewModel =
        EditUserViewModel(userId, repository, flowOf(LOGGED_IN_USER_ID)).also { advanceUntilIdle() }

    @Test
    fun openingOwnAccount_setsIsOwnAccount() = runTest {
        val state = openedViewModel(LOGGED_IN_USER_ID).uiState.value

        assertEquals(LOGGED_IN_USER_ID, state.user?.id)
        assertTrue(state.isOwnAccount)
    }

    @Test
    fun openingAnotherUser_doesNotSetIsOwnAccount() = runTest {
        val state = openedViewModel(OTHER_USER_ID).uiState.value

        assertEquals(OTHER_USER_ID, state.user?.id)
        assertFalse(state.isOwnAccount)
    }
}
