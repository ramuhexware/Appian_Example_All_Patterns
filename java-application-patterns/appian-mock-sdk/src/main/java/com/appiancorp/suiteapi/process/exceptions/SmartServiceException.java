package com.appiancorp.suiteapi.process.exceptions;

public class SmartServiceException extends Exception {
    private final String errorCode;

    public SmartServiceException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public SmartServiceException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
