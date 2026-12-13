package com.example.paypulse.domain.user

sealed class UserManagementException(cause: Throwable? = null) : Exception(cause)

class EmailAlreadyExistsException : UserManagementException()

class LastActiveAdminException : UserManagementException()

class SelfActionNotAllowedException : UserManagementException()

class UserNotFoundException : UserManagementException()

class UserRequestFailedException(cause: Throwable) : UserManagementException(cause)
