package com.vehiclerental.exceptions;

public class AutoWorldException extends RuntimeException {
    public AutoWorldException(String message) {
        super(message);
    }
    public AutoWorldException(String message, Throwable cause) {
        super(message, cause);
    }
}