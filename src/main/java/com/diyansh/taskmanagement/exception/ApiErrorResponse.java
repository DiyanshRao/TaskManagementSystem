package com.diyansh.taskmanagement.exception;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Standard API error response.
 */
public record ApiErrorResponse(

        LocalDateTime timestamp,

        int status,

        String error,

        String message,

        String path,

        Map<String, List<String>> validationErrors

) {
}