package com.example.paypulse.exception;

public class SelfActionNotAllowedException extends ApiException {

    public SelfActionNotAllowedException() {
        super(ErrorCode.SELF_ACTION_NOT_ALLOWED);
    }
}
