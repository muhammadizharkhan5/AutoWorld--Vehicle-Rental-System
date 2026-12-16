package com.vehiclerental.exceptions;

public class ValidationException extends AutoWorldException {
    public ValidationException(String message) {
        super(message);
    }
    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}