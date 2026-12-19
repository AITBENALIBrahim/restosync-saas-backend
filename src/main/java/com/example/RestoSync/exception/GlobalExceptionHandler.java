package com.example.RestoSync.exception;

import com.example.RestoSync.multitenancy.TenantContext;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
    // 1. Invalid input errors (e.g., empty request, quantity of 0, insufficient payment amount) -> 400 Bad Request
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiErrorResponse> handleIllegalArgument(IllegalArgumentException ex, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Invalid data", ex.getMessage(), request);
    }

    // 2. Field validation errors (@Valid in DTOs) -> 400 Bad Request
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidationExceptions(MethodArgumentNotValidException ex, HttpServletRequest request) {
        String errors = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining(" | "));
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Data validation error", errors, request);
    }

    // 3. Login errors (incorrect username or password) -> 401 Unauthorized
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiErrorResponse> handleBadCredentials(BadCredentialsException ex, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.UNAUTHORIZED, "Authentication failed", "Incorrect username or password!", request);
    }

    // 4. Authorization and multi-branch access errors (e.g., insufficient role like ROLE_MANAGER, or attempting to access another branch) -> 403 Forbidden
    @ExceptionHandler({AccessDeniedException.class, SecurityException.class})
    public ResponseEntity<ApiErrorResponse> handleAccessDenied(Exception ex, HttpServletRequest request) {
        String message = ex instanceof SecurityException
                ? ex.getMessage()
                : "You do not have sufficient permissions to perform this action!";
        return buildErrorResponse(HttpStatus.FORBIDDEN, "Access denied", message, request);
    }

    // 5. "Not Found" errors -> 404 Not Found
    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ApiErrorResponse> handleNotFound(NoSuchElementException ex, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, "Item not found", ex.getMessage(), request);
    }

    // 6. Concurrency and state conflict errors (e.g., reserved table, pre-paid order, Optimistic Locking) -> 409 Conflict
    @ExceptionHandler({IllegalStateException.class, ObjectOptimisticLockingFailureException.class})
    public ResponseEntity<ApiErrorResponse> handleConflict(Exception ex, HttpServletRequest request) {
        String message = ex instanceof ObjectOptimisticLockingFailureException
                ? "A conflict occurred during a concurrent update; please try again."
                : ex.getMessage();
        return buildErrorResponse(HttpStatus.CONFLICT, "Operation state conflict", message, request);
    }

    // 7. General runtime errors (e.g., product or order not found) -> 400 Bad Request
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiErrorResponse> handleRuntimeException(RuntimeException ex, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Operation execution error", ex.getMessage(), request);
    }

    // 8. Any unexpected server-side error -> 500 Internal Server Error
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleGlobalException(Exception ex, HttpServletRequest request) {
        System.err.println("[Critical Server Error] " + ex.getMessage());
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error", "An unexpected error occurred; please contact technical support.", request);
    }

    private ResponseEntity<ApiErrorResponse> buildErrorResponse(
            HttpStatus status,
            String error,
            String message,
            HttpServletRequest request) {

        ApiErrorResponse response = new ApiErrorResponse(
                LocalDateTime.now(),
                status.value(),
                error,
                message,
                request.getRequestURI(),
                TenantContext.getCurrentBranch()
        );

        return new ResponseEntity<>(response, status);
    }
}
