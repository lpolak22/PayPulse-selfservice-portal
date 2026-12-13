package com.example.paypulse.ui.users.form

import com.example.paypulse.domain.user.User
import com.example.paypulse.domain.user.UserStatus

enum class EditUserDialog { DEACTIVATE, DELETE }

data class EditUserUiState(
    val user: User? = null,
    val form: UserFormUiState = UserFormUiState(),
    val status: UserStatus = UserStatus.ACTIVE,
    val isLoading: Boolean = true,
    val loadFailed: Boolean = false,
    val dialog: EditUserDialog? = null,
    val isDeleted: Boolean = false,
    val isOwnAccount: Boolean = false
) {
    val canToggleActive: Boolean
        get() = status != UserStatus.PENDING_ACTIVATION
}