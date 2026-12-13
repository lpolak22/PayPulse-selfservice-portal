package com.example.paypulse.ui.users

import com.example.paypulse.domain.auth.SessionState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal fun Flow<SessionState>.loggedInUserId(): Flow<Long?> =
    map { (it as? SessionState.LoggedIn)?.user?.id }
