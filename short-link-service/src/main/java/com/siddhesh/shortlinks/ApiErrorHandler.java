package com.siddhesh.shortlinks;

import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiErrorHandler {
    private static final Logger log = LoggerFactory.getLogger(ApiErrorHandler.class);

    @ExceptionHandler(ApiException.class)
    ResponseEntity<?> expected(ApiException ex) {
        return ResponseEntity.status(ex.status).body(Map.of("error", ex.error, "fields", ex.fields));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<?> malformedBody(HttpMessageNotReadableException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", "validation_failed",
                "fields", Map.of("body", "must contain valid JSON")));
    }

    @ExceptionHandler(DataAccessException.class)
    ResponseEntity<?> databaseUnavailable(DataAccessException ex) {
        // Do not log request bodies, target URLs or database exception messages containing data.
        log.error("Database operation failed: {}", ex.getClass().getSimpleName());
        return ResponseEntity.status(503).header("Retry-After", "5")
                .body(Map.of("error", "service_unavailable", "message", "Please try again later"));
    }
}
