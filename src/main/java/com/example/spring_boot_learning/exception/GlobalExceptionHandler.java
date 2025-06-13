package com.example.spring_boot_learning.exception;

import com.example.spring_boot_learning.config.ApiResponse;
import com.example.spring_boot_learning.config.Constant;
import jakarta.persistence.EntityNotFoundException;
import org.hibernate.exception.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.security.sasl.AuthenticationException;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(err ->
                errors.put(err.getField(), err.getDefaultMessage())
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse("validation_error", errors));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse> handleAllOther(Exception ex) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        String baseMessage = Constant.API_CALL_ERROR;
        String message = ex.getMessage() != null ? ex.getMessage() : baseMessage;

        StackTraceElement[] trace = ex.getStackTrace();
        for (StackTraceElement element : trace) {
            if (element.getClassName().startsWith(Constant.PACKAGE_NAME)) {
                logger.error(Constant.YELLOW + Constant.ERROR_MESSAGE + Constant.RED + ex.getMessage() + Constant.RESET);
                logger.error(Constant.YELLOW + "{}: at {}.{}({}:{})",
                        ex.getClass().getSimpleName(),
                        element.getClassName(),
                        element.getMethodName(),
                        element.getFileName(),
                        element.getLineNumber() + Constant.RESET);

                break;
            }
        }
        if (ex instanceof EntityNotFoundException) {
            message = message != null ? message : Constant.ENTITY_NOT_FOUND_EXCEPTION;
            status = HttpStatus.NOT_FOUND;
        } else if (ex instanceof IllegalArgumentException) {
            message = message != null ? message : Constant.INVALID_ARGUMENTS_EXCEPTION;
            status = HttpStatus.BAD_REQUEST;
        } else if (ex instanceof EmptyResultDataAccessException) {
            message = message != null ? message : Constant.NO_RESULT_FOUND_EXCEPTION;
            status = HttpStatus.NOT_FOUND;
        } else if (ex instanceof DataIntegrityViolationException) {
            message = message != null ? message : Constant.DATA_INTEGRITY_EXCEPTION;
            status = HttpStatus.CONFLICT;
        } else if (ex instanceof HttpMessageNotReadableException) {
            message = message != null ? message : Constant.MALFORMED_JSON_EXCEPTION;
            status = HttpStatus.BAD_REQUEST;
        } else if (ex instanceof NoSuchElementException) {
            message = message != null ? message : Constant.NO_SUCH_ELEMENT_EXCEPTION;
            status = HttpStatus.BAD_REQUEST;
        } else if (ex instanceof ConstraintViolationException) {
            message = message != null ? message : Constant.CONSTRAINT_VIOLATION_EXCEPTION;
            status = HttpStatus.BAD_REQUEST;
        } else if (ex instanceof AccessDeniedException) {
            message = message != null ? message : Constant.ACCESS_DENIED_EXCEPTION;
            status = HttpStatus.FORBIDDEN;
        } else if (ex instanceof AuthenticationException) {
            message = message != null ? message : Constant.AUTHENTICATION_FAILED_EXCEPTION;
            status = HttpStatus.UNAUTHORIZED;
        }

        return ResponseEntity.status(status).body(new ApiResponse(Constant.ERROR, message));
    }

}

