package com.example.proxnet.exception;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    /**
     * Estrutura padrão para respostas de erro da API. Utilizada pelo
     * `GlobalExceptionHandler` para normalizar status, mensagens e
     * detalhes adicionais quando aplicável.
     */

    private String timestamp;
    private int status;
    private String error;
    private String message;
    private List<?> errors;

    public ErrorResponse() {}

    public ErrorResponse(int status, String error, String message) {
        this.timestamp = Instant.now().toString();
        this.status = status;
        this.error = error;
        this.message = message;
    }

    public ErrorResponse(int status, String error, String message, List<?> errors) {
        this.timestamp = Instant.now().toString();
        this.status = status;
        this.error = error;
        this.message = message;
        this.errors = errors;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public int getStatus() {
        return status;
    }

    public String getError() {
        return error;
    }

    public String getMessage() {
        return message;
    }

    public List<?> getErrors() {
        return errors;
    }
}
