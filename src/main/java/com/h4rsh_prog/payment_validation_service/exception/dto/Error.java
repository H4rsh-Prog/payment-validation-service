package com.h4rsh_prog.payment_validation_service.exception.dto;

import org.springframework.http.HttpStatus;

public class Error extends RuntimeException {
    private final String code;
    private final HttpStatus status;
    private final String message;

    public Error(String code, HttpStatus status, String message) {
        this.code = code;
        this.status = status;
        this.message = message;
    }
    
    public String getCode() {
        return code;
    }
    public HttpStatus getStatus() {
        return status;
    }
    public String getMessage() {
        return message;
    }
}
