package com.cavelagna.infra;

import com.cavelagna.exception.BusinessException;
import com.cavelagna.exception.DuplicateResourceException;
import com.cavelagna.exception.InvalidArgumentException;
import com.cavelagna.exception.ResourceNotFoundException;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<GlobalErrorMessage> handleResourceNotFound(ResourceNotFoundException e) {
        return buildResponse(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(InvalidArgumentException.class)
    public ResponseEntity<GlobalErrorMessage> handleInvalidArgument(InvalidArgumentException e) {
        return buildResponse(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<GlobalErrorMessage> handleDuplicateResource(DuplicateResourceException e) {
        return buildResponse(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<GlobalErrorMessage> handleBusiness(BusinessException e) {
        return buildResponse(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<GlobalErrorMessage> handleDataIntegrity(DataIntegrityViolationException e) {
        String rootMessage = e.getMostSpecificCause().getMessage();
        log.warn("Data integrity violation: {}", rootMessage);

        String message = "Data integrity violation.";
        if (rootMessage != null && rootMessage.toLowerCase().contains("uk_users_email")) {
            message = "Email already in use.";
        }
        return buildResponse(HttpStatus.CONFLICT, message);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<GlobalErrorMessage> handleValidation(MethodArgumentNotValidException e) {
        String errors = e.getBindingResult().getFieldErrors().stream().map(err -> err.getField() + ": " + err.getDefaultMessage()).collect(Collectors.joining("; "));
        return buildResponse(HttpStatus.BAD_REQUEST, errors);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<GlobalErrorMessage> handleException(Exception e) {
        log.error("Unexpected error.", e);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected internal server error.");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<GlobalErrorMessage> handleUnreadableMessage(HttpMessageNotReadableException e) {
        return buildResponse(HttpStatus.BAD_REQUEST, "Malformed JSON or invalid field type in request body.");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<GlobalErrorMessage> handleNoResourceFound(NoResourceFoundException e) {
        return buildResponse(HttpStatus.NOT_FOUND, "Resource not found.");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<GlobalErrorMessage> handleIllegalArgument(IllegalArgumentException e) {
        return buildResponse(HttpStatus.BAD_REQUEST, "Invalid argument provided.");
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<GlobalErrorMessage> handleConstraintViolation(ConstraintViolationException e) {
        String errors = e.getConstraintViolations().stream().map(
                        violation -> {
                            String path = violation.getPropertyPath().toString();
                            String field = path.contains(".") ? path.substring(path.lastIndexOf('.') + 1) : path;
                            return field + ": " + violation.getMessage();
                        })
                .collect(Collectors.joining("; "));

        String message = errors.isBlank() ? "Invalid request parameter." : errors;
        return buildResponse(HttpStatus.BAD_REQUEST, message);
    }

    private ResponseEntity<GlobalErrorMessage> buildResponse(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(new GlobalErrorMessage(status, message));
    }
}
