package com.votenow.common;

import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Centralized REST exception mapper that converts backend exceptions into a uniform {@link ApiError} JSON response.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private final Clock clock;

    public GlobalExceptionHandler(Clock clock) {
        this.clock = clock;
    }

    // Business / Domain errors (400/401/403/404/409/429) — explicitly thrown via ApiException (adds Retry-After for 429 rate limits)
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ApiError> handleApiException(ApiException ex) {
        HttpHeaders headers = new HttpHeaders();
        if (ex.getRetryAfterSeconds() != null) {
            headers.set(HttpHeaders.RETRY_AFTER, String.valueOf(ex.getRetryAfterSeconds()));
        }
        ApiError body = new ApiError(
                clock.instant(),
                ex.getStatus().value(),
                ex.getCode(),
                ex.getMessage(),
                ex.getFieldErrors()
        );
        return ResponseEntity.status(ex.getStatus()).headers(headers).body(body);
    }

    // 400 VALIDATION_ERROR — Spring @Valid request DTO validation failures (populates fieldErrors map)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fields = new LinkedHashMap<>();
        for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
            fields.putIfAbsent(fe.getField(), fe.getDefaultMessage());
        }
        ApiError body = new ApiError(
                clock.instant(),
                HttpStatus.BAD_REQUEST.value(),
                "VALIDATION_ERROR",
                "One or more fields are invalid",
                fields
        );
        return ResponseEntity.badRequest().body(body);
    }

    // 400 DISALLOWED_FIELD / MALFORMED_REQUEST — unknown/forbidden JSON field or broken/unreadable JSON body
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleUnreadable(HttpMessageNotReadableException ex) {
        Throwable cause = ex.getCause();
        if (cause instanceof UnrecognizedPropertyException upe) {
            String field = upe.getPropertyName();
            ApiError body = new ApiError(
                    clock.instant(),
                    HttpStatus.BAD_REQUEST.value(),
                    "DISALLOWED_FIELD",
                    "Field '" + field + "' is not allowed in this request",
                    Map.of(field, "Field is not allowed")
            );
            return ResponseEntity.badRequest().body(body);
        }
        ApiError body = new ApiError(
                clock.instant(),
                HttpStatus.BAD_REQUEST.value(),
                "MALFORMED_REQUEST",
                "Request body is malformed or missing required JSON fields",
                Map.of()
        );
        return ResponseEntity.badRequest().body(body);
    }

    // 400 INVALID_PARAMETER — path variable or query param type conversion failed (e.g. malformed UUID or invalid enum)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String name = ex.getName();
        ApiError body = new ApiError(
                clock.instant(),
                HttpStatus.BAD_REQUEST.value(),
                "INVALID_PARAMETER",
                "Invalid value for parameter '" + name + "'",
                Map.of(name, "Invalid format")
        );
        return ResponseEntity.badRequest().body(body);
    }

    // 409 CONCURRENT_MODIFICATION — optimistic locking conflict when two requests edit the same row simultaneously
    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ApiError> handleOptimisticLock(OptimisticLockingFailureException ex) {
        ApiError body = new ApiError(
                clock.instant(),
                HttpStatus.CONFLICT.value(),
                "CONCURRENT_MODIFICATION",
                "Resource was modified concurrently; please refresh and retry",
                Map.of()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }

    // 409 DATA_CONFLICT — PostgreSQL unique/FK constraint violation (e.g. concurrent duplicate vote on (user_id, entry_id))
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleIntegrityViolation(DataIntegrityViolationException ex) {
        ApiError body = new ApiError(
                clock.instant(),
                HttpStatus.CONFLICT.value(),
                "DATA_CONFLICT",
                "Operation violates a uniqueness or relational integrity constraint",
                Map.of()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }

    // 403 FORBIDDEN — Spring Security role/authorization denial (e.g. non-Admin accessing /api/v1/admin/**)
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> handleAccessDenied(AccessDeniedException ex) {
        ApiError body = new ApiError(
                clock.instant(),
                HttpStatus.FORBIDDEN.value(),
                "FORBIDDEN",
                "You do not have permission to perform this action",
                Map.of()
        );
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
    }

    // 500 INTERNAL_ERROR — catch-all fallback for unhandled server/DB exceptions (avoids leaking internal stack traces)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpected(Exception ex) {
        log.error("Unhandled exception while processing request", ex);
        ApiError body = new ApiError(
                clock.instant(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "INTERNAL_ERROR",
                "An unexpected error occurred",
                Map.of()
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}
