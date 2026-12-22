package com.urlshortener.shared;

import org.springframework.http.HttpStatus;

public class ApiException extends RuntimeException {
    private final HttpStatus status;
    private final String type;

    public ApiException(HttpStatus status, String type, String message) {
        super(message);
        this.status = status;
        this.type = type;
    }

    public HttpStatus status() { return status; }
    public String type() { return type; }

    public static ApiException badRequest(String msg) {
        return new ApiException(HttpStatus.BAD_REQUEST, "https://urlshortener.example/problems/validation", msg);
    }
    public static ApiException unauthorized(String msg) {
        return new ApiException(HttpStatus.UNAUTHORIZED, "https://urlshortener.example/problems/unauthorized", msg);
    }
    public static ApiException notFound(String msg) {
        return new ApiException(HttpStatus.NOT_FOUND, "https://urlshortener.example/problems/not-found", msg);
    }
    public static ApiException gone(String msg) {
        return new ApiException(HttpStatus.GONE, "https://urlshortener.example/problems/gone", msg);
    }
    public static ApiException conflict(String msg) {
        return new ApiException(HttpStatus.CONFLICT, "https://urlshortener.example/problems/conflict", msg);
    }
    public static ApiException tooManyRequests(String msg) {
        return new ApiException(HttpStatus.TOO_MANY_REQUESTS, "https://urlshortener.example/problems/rate-limited", msg);
    }
    public static ApiException unavailable(String msg) {
        return new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "https://urlshortener.example/problems/unavailable", msg);
    }
}
