package com.urlshortener.controller;

import java.util.Objects;

import com.urlshortener.config.TraceFilter;
import com.urlshortener.shared.ApiException;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.util.stream.Collectors;

/** One RFC 9457 error shape everywhere. Design: docs/design/html/api.html */
@RestControllerAdvice
public class ErrorHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ProblemDetail> handle(ApiException ex, HttpServletRequest req) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(Objects.requireNonNull(ex.status()), ex.getMessage());
        pd.setType(Objects.requireNonNull(URI.create(ex.type())));
        pd.setTitle(ex.status().getReasonPhrase());
        pd.setInstance(URI.create(req.getRequestURI()));
        pd.setProperty("traceId", TraceFilter.currentTraceId(req));
        return ResponseEntity.status(Objects.requireNonNull(ex.status())).body(pd);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleValidation(MethodArgumentNotValidException ex,
                                                            HttpServletRequest req) {
        String detail = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .collect(Collectors.joining("; "));
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(Objects.requireNonNull(HttpStatus.BAD_REQUEST), detail);
        pd.setType(Objects.requireNonNull(URI.create("https://urlshortener.example/problems/validation")));
        pd.setTitle("Bad Request");
        pd.setInstance(URI.create(req.getRequestURI()));
        pd.setProperty("traceId", TraceFilter.currentTraceId(req));
        return ResponseEntity.badRequest().body(pd);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleGeneric(Exception ex, HttpServletRequest req) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error");
        pd.setType(Objects.requireNonNull(URI.create("https://urlshortener.example/problems/internal")));
        pd.setTitle("Internal Server Error");
        pd.setInstance(URI.create(req.getRequestURI()));
        pd.setProperty("traceId", TraceFilter.currentTraceId(req));
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(pd);
    }
}
