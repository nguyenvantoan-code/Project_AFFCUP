package com.rikkie.bongda.exception;

import org.springframework.http.HttpStatusCode;

/**
 * Exception thrown when an external API call fails with a non-OK status.
 */
public class ExternalApiException extends RuntimeException {

    private final HttpStatusCode status;
    private final String body;

    public ExternalApiException(HttpStatusCode status, String body) {
        super("External API responded with status " + status + ": " + body);
        this.status = status;
        this.body = body;
    }

    public HttpStatusCode getStatus() {
        return status;
    }

    public String getBody() {
        return body;
    }
}


