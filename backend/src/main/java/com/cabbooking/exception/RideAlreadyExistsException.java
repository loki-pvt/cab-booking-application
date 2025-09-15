package com.cabbooking.exception;

public class RideAlreadyExistsException extends RuntimeException {
    public RideAlreadyExistsException(String message) {
        super(message);
    }
}