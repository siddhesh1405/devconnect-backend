package com.siddhesh.shortlinks;

import java.util.Map;
import org.springframework.http.HttpStatus;

public class ApiException extends RuntimeException {
    final HttpStatus status;
    final String error;
    final Map<String, String> fields;

    public ApiException(HttpStatus status, String error, Map<String, String> fields) {
        super(error);
        this.status = status;
        this.error = error;
        this.fields = fields;
    }
}
