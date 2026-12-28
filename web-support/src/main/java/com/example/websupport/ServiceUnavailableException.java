package com.example.websupport;

/** Another service could not be reached or failed. Returned to callers as 503. */
public class ServiceUnavailableException extends RuntimeException {

    public ServiceUnavailableException(String service, Throwable cause) {
        super(service + " is not available", cause);
    }
}
