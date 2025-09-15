package com.cabbooking.exception;

public class RideNotEndedException extends RuntimeException {
    public RideNotEndedException(String message) {
        super(message);
    }
}