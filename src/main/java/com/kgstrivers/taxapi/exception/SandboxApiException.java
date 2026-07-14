package com.kgstrivers.taxapi.exception;

public class SandboxApiException extends RuntimeException {

    private final int statusCode;

    public SandboxApiException(int statusCode, String message) {
        super(message);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}
