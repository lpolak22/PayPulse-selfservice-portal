package com.example.paypulse.ui.outlets.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.paypulse.data.AppContainer
import com.example.paypulse.domain.outlet.OutletDetailsResult
import com.example.paypulse.domain.outlet.OutletError
import com.example.paypulse.domain.outlet.OutletRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class OutletDetailsViewModel(
    private val outletId: Long,
    private val repository: OutletRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<OutletDetailsUiState>(OutletDetailsUiState.Loading)
    val uiState: StateFlow<OutletDetailsUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        load()
    }

    fun onRetry() {
        load()
    }

    private fun load() {
        loadJob?.cancel()
        _uiState.value = OutletDetailsUiState.Loading
        loadJob = viewModelScope.launch {
            _uiState.value = repository.details(outletId).toUiState()
        }
    }

    private fun OutletDetailsResult.toUiState(): OutletDetailsUiState = when (this) {
        is OutletDetailsResult.Success -> OutletDetailsUiState.Loaded(details)
        is OutletDetailsResult.Failure ->
            if (error == OutletError.OUTLET_NOT_FOUND) OutletDetailsUiState.NotFound
            else OutletDetailsUiState.Error(error)
    }

    companion object {
        fun factory(outletId: Long): ViewModelProvider.Factory = viewModelFactory {
            initializer { OutletDetailsViewModel(outletId, AppContainer.outletRepository) }
        }
    }
}
