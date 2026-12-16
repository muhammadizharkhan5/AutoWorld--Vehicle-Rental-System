package com.vehiclerental.exceptions;

public class VehicleUnavailableException extends AutoWorldException {
    public VehicleUnavailableException(String message) {
        super(message);
    }
    public VehicleUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}