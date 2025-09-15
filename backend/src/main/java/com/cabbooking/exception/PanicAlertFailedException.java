package com.cabbooking.exception;

public class PanicAlertFailedException extends RuntimeException {
    public PanicAlertFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}
