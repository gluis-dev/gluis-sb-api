package com.argano.productivityPulseApi.exception;

public class InternalServerException extends RuntimeException {
    private String details;

    public InternalServerException(String message, String details) {
        super(message);
        this.details = details;
    }

    public String getDetails() {
        return details;
    }
}
