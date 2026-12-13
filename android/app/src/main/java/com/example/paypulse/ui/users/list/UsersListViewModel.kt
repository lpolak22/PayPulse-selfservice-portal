package com.example.paypulse.ui.users.list

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.paypulse.data.AppContainer
import com.example.paypulse.domain.user.User
import com.example.paypulse.domain.user.UserRepository
import kotlin.coroutines.cancellation.CancellationException
import com.example.paypulse.ui.users.loggedInUserId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private enum class LoadState { LOADING, LOADED, FAILED }

class UsersListViewModel(
    private val repository: UserRepository,
    currentUserId: Flow<Long?>
) : ViewModel() {

    var query by mutableStateOf("")
        private set

    private val loadState = MutableStateFlow(LoadState.LOADING)

    val uiState: StateFlow<UsersListUiState> =
        combine(
            repository.users.onStart { emit(emptyList()) },
            loadState,
            snapshotFlow { query },
            currentUserId
        ) { users, load, term, ownId -> uiStateOf(users, load, term).copy(currentUserId = ownId) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = UsersListUiState()
            )

    init {
        load()
    }

    fun onQueryChange(value: String) {
        query = value
    }

    fun onRetry() = load()

    private fun load() {
        loadState.value = LoadState.LOADING
        viewModelScope.launch {
            loadState.value = try {
                repository.refresh()
                LoadState.LOADED
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                LoadState.FAILED
            }
        }
    }

    private fun uiStateOf(users: List<User>, load: LoadState, term: String): UsersListUiState =
        if (load == LoadState.LOADED) {
            UsersListUiState(isLoading = false, users = users.filter { it.matches(term) }, totalCount = users.size)
        } else {
            UsersListUiState(isLoading = load == LoadState.LOADING, isError = load == LoadState.FAILED)
        }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                UsersListViewModel(AppContainer.userRepository, AppContainer.authRepository.sessionState.loggedInUserId())
            }
        }
    }
}

private fun User.matches(query: String): Boolean {
    val term = query.trim()
    return term.isEmpty() ||
            fullName.contains(term, ignoreCase = true) ||
            email.contains(term, ignoreCase = true)
}
