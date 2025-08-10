package com.example.a_to_c_appuser_service.exception;

import com.example.a_to_c_appuser_service.config.ApiResponse;
import com.example.a_to_c_appuser_service.constants.ErrorResponseConstants;
import com.example.a_to_c_appuser_service.constants.SuccessResponseConstants;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.NoResultException;
import org.slf4j.Logger;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.BindException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import javax.security.sasl.AuthenticationException;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BindException.class)
    public ResponseEntity<ApiResponse<?>> handleBindException(BindException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error -> {
            errors.put(error.getField(), error.getDefaultMessage());
        });
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ApiResponse<>("validation_error", errors));
    }
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<?>> handleConstraintViolation(ConstraintViolationException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getConstraintViolations().forEach(error ->
                errors.put("parameter", error.getMessage())
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ApiResponse<>("validation_error", errors));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<?>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(err ->
                errors.put(err.getField(), err.getDefaultMessage())
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse<>("validation_error", errors));
    }
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ApiResponse<?>> handleHandlerMethodValidation(HandlerMethodValidationException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getAllValidationResults().forEach(result ->
                result.getResolvableErrors().forEach(error ->
                        errors.put(result.getMethodParameter().getParameterName(), error.getDefaultMessage())
                )
        );
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ApiResponse<>("validation_error", errors));
    }
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<?>> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        String message = String.format("Method %s is not supported for this endpoint. Supported methods: %s",
                ex.getMethod(),
                ex.getSupportedHttpMethods());
        return ResponseEntity
                .status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(new ApiResponse<>("method_not_allowed", message));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<?>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String paramName = ex.getName();
        String requiredType = ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "unknown";
        String message = String.format("Parameter '%s' must be of type %s", paramName, requiredType);
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ApiResponse<>("invalid_parameter", message));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<?>> handleAllOther(Exception ex) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        String baseMessage = ErrorResponseConstants.API_CALL_ERROR;
        String message = ex.getMessage() != null ? ex.getMessage() : baseMessage;

        StackTraceElement[] trace = ex.getStackTrace();
        for (StackTraceElement element : trace) {
            if (element.getClassName().startsWith(SuccessResponseConstants.PACKAGE_NAME)) {
                logger.error(SuccessResponseConstants.YELLOW + ErrorResponseConstants.ERROR_MESSAGE + SuccessResponseConstants.RED + ex.getMessage() + SuccessResponseConstants.RESET);
                logger.error(SuccessResponseConstants.YELLOW + "{}: at {}.{}({}:{})",
                        ex.getClass().getSimpleName(),
                        element.getClassName(),
                        element.getMethodName(),
                        element.getFileName(),
                        element.getLineNumber() + SuccessResponseConstants.RESET);
                break;
            }
        }
        if (ex instanceof EntityNotFoundException) {
            message = message != null ? message : ErrorResponseConstants.ENTITY_NOT_FOUND_EXCEPTION;
            status = HttpStatus.NOT_FOUND;
        } else if (ex instanceof IllegalStateException) {
            message = message != null ? message : ErrorResponseConstants.SERVER_ENCOUNTERED_EXCEPTION;
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        } else if (ex instanceof IllegalArgumentException) {
            message = message != null ? message : ErrorResponseConstants.INVALID_ARGUMENTS_EXCEPTION;
            status = HttpStatus.BAD_REQUEST;
        } else if (ex instanceof EmptyResultDataAccessException) {
            message = message != null ? message : ErrorResponseConstants.NO_RESULT_FOUND_EXCEPTION;
            status = HttpStatus.NOT_FOUND;
        } else if (ex instanceof DataIntegrityViolationException) {
            message = message != null ? message : ErrorResponseConstants.DATA_INTEGRITY_EXCEPTION;
            status = HttpStatus.CONFLICT;
        } else if (ex instanceof HttpMessageNotReadableException) {
            message = message != null ? message : ErrorResponseConstants.MALFORMED_JSON_EXCEPTION;
            status = HttpStatus.BAD_REQUEST;
        } else if (ex instanceof NoSuchElementException) {
            message = message != null ? message : ErrorResponseConstants.NO_SUCH_ELEMENT_EXCEPTION;
            status = HttpStatus.BAD_REQUEST;
        } else if (ex instanceof ConstraintViolationException) {
            message = message != null ? message : ErrorResponseConstants.CONSTRAINT_VIOLATION_EXCEPTION;
            status = HttpStatus.BAD_REQUEST;
        } else if (ex instanceof AccessDeniedException) {
            message = message != null ? message : ErrorResponseConstants.ACCESS_DENIED_EXCEPTION;
            status = HttpStatus.FORBIDDEN;
        } else if (ex instanceof AuthenticationException) {
            message = message != null ? message : ErrorResponseConstants.AUTHENTICATION_FAILED_EXCEPTION;
            status = HttpStatus.UNAUTHORIZED;
        } else if (ex instanceof UsernameNotFoundException) {
            message = message != null ? message : ErrorResponseConstants.USERNAME_NOT_FOUND_EXCEPTION;
            status = HttpStatus.UNAUTHORIZED;
        } else if (ex instanceof NoResourceFoundException) {
            message = message != null ? message : ErrorResponseConstants.REQUESTED_RESOURCE_NOT_FOUND_EXCEPTION;
            status = HttpStatus.NOT_FOUND;
        } else if (ex instanceof NoHandlerFoundException) {
            message = message != null ? message : ErrorResponseConstants.ENDPOINT_NOT_FOUND_EXCEPTION;
            status = HttpStatus.NOT_FOUND;
        }else if (ex instanceof NoResultException){
            message =  ErrorResponseConstants.NO_RESULT_FOUND_EXCEPTION;
            status = HttpStatus.NOT_FOUND;
        }

        return ResponseEntity.status(status).body(new ApiResponse<>(ErrorResponseConstants.ERROR, message));
    }
}

