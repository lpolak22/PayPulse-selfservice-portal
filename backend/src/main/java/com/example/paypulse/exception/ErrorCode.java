package com.example.paypulse.exception;

import org.springframework.http.HttpStatus;

public enum ErrorCode {

    VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "One or more fields are invalid."),
    BAD_REQUEST(HttpStatus.BAD_REQUEST, "The request is malformed or has invalid parameters."),
    RANGE_TOO_LARGE(HttpStatus.BAD_REQUEST, "The date range must not be longer than 13 months."),
    INVALID_PERIOD(HttpStatus.BAD_REQUEST, "The end date must not be before the start date."),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "Authentication is required."),
    FORBIDDEN(HttpStatus.FORBIDDEN, "You do not have permission to perform this action."),
    NOT_FOUND(HttpStatus.NOT_FOUND, "The requested resource was not found."),
    NO_DATA(HttpStatus.NOT_FOUND, "There is no data for the selected criteria."),
    METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, "This method is not supported for this resource."),
    NOT_ACCEPTABLE(HttpStatus.NOT_ACCEPTABLE, "This resource is only available as JSON."),
    UNSUPPORTED_MEDIA_TYPE(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "The request body must be JSON."),
    CONFLICT(HttpStatus.CONFLICT, "The request conflicts with the current state of the resource."),
    USER_EMAIL_EXISTS(HttpStatus.CONFLICT, "A user with this email already exists."),
    LAST_ADMIN(HttpStatus.CONFLICT, "The last active admin of the organisation cannot be deleted, deactivated or demoted."),
    SELF_ACTION_NOT_ALLOWED(HttpStatus.CONFLICT, "You cannot delete, deactivate or change the role of your own account."),
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "Invalid email or password."),
    ACCOUNT_INACTIVE(HttpStatus.FORBIDDEN, "Your account is deactivated. Please contact your admin."),
    ACCOUNT_LOCKED(HttpStatus.LOCKED, "Your account is locked after too many failed login attempts. Please try again later."),
    ACCOUNT_PENDING_ACTIVATION(HttpStatus.FORBIDDEN, "Your account is not activated yet. Please use the link from your activation email."),
    INVALID_REFRESH_TOKEN(HttpStatus.UNAUTHORIZED, "The session has expired. Please log in again."),
    ACTIVATION_TOKEN_INVALID(HttpStatus.BAD_REQUEST, "The activation link is not valid."),
    ACTIVATION_TOKEN_EXPIRED(HttpStatus.GONE, "The activation link has expired. Please ask your admin for a new one."),
    ACTIVATION_TOKEN_USED(HttpStatus.GONE, "The activation link has already been used. Please ask your admin for a new one."),
    PASSWORD_RESET_TOKEN_INVALID(HttpStatus.BAD_REQUEST, "The password reset link is not valid."),
    PASSWORD_RESET_TOKEN_EXPIRED(HttpStatus.GONE, "The password reset link has expired. Please request a new one."),
    PASSWORD_RESET_TOKEN_USED(HttpStatus.GONE, "The password reset link has already been used. Please request a new one."),
    PASSWORD_RESET_RATE_LIMITED(HttpStatus.TOO_MANY_REQUESTS, "Too many password reset requests. Please try again later."),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred.");

    private final HttpStatus status;
    private final String defaultMessage;

    ErrorCode(HttpStatus status, String defaultMessage) {
        this.status = status;
        this.defaultMessage = defaultMessage;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getDefaultMessage() {
        return defaultMessage;
    }
}