package com.example.proxnet.exception;

import java.util.List;
import java.util.stream.Collectors;

import com.google.firebase.auth.FirebaseAuthException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Tratador global de exceções que transforma exceções Java/Framework
     * em `ErrorResponse` consumíveis pela API REST.
     * - validações (400)
     * - falhas de autenticação (401)
     * - erros gerais (500)
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(MethodArgumentNotValidException ex) {
        List<?> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> new java.util.LinkedHashMap<String, String>() {{ put("field", fe.getField()); put("message", fe.getDefaultMessage()); }})
                .collect(Collectors.toList());

        ErrorResponse resp = new ErrorResponse(HttpStatus.BAD_REQUEST.value(), "Validation Failed", "Field validation failed", errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(resp);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(ConstraintViolationException ex) {
        List<?> errors = ex.getConstraintViolations().stream()
                .map(cv -> new java.util.LinkedHashMap<String, String>() {{ put("path", cv.getPropertyPath().toString()); put("message", cv.getMessage()); }})
                .collect(Collectors.toList());

        ErrorResponse resp = new ErrorResponse(HttpStatus.BAD_REQUEST.value(), "Constraint Violation", "Validation constraint violations", errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(resp);
    }

    @ExceptionHandler(FirebaseAuthException.class)
    public ResponseEntity<ErrorResponse> handleFirebaseAuth(FirebaseAuthException ex) {
        ErrorResponse resp = new ErrorResponse(HttpStatus.UNAUTHORIZED.value(), "Authentication failed", ex.getMessage());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(resp);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(Exception ex) {
        ErrorResponse resp = new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Internal Server Error", ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(resp);
    }
}
