package com.barhop.common.exception;

import java.util.Map;

/**
 * Unified error body returned by {@link GlobalExceptionHandler}.
 *
 * Example (validation failure):
 * <pre>
 * {
 *   "error": "Validation Failed",
 *   "message": "Request validation failed",
 *   "fieldErrors": {
 *     "startTime": "Start time must be in the future",
 *     "title": "Title is required"
 *   }
 * }
 * </pre>
 */
public record ErrorResponse(
        String error,
        String message,
        Map<String, String> fieldErrors
) {}
