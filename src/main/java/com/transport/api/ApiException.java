package com.transport.api;

/** A user-displayable failure returned by an external geocoding service. */
public class ApiException extends Exception {

    public ApiException(String userMessage) {
        super(userMessage);
    }

    public ApiException(String userMessage, Throwable cause) {
        super(userMessage, cause);
    }
}
