package com.vehiclerental.exceptions;

public class DatabaseConnectionException extends AutoWorldException {
    public DatabaseConnectionException(String message) {
        super(message);
    }
    public DatabaseConnectionException(String message, Throwable cause) {
        super(message, cause);
    }
}