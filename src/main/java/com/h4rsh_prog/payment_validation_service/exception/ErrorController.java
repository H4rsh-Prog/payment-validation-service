package com.h4rsh_prog.payment_validation_service.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.h4rsh_prog.payment_validation_service.constant.ErrorEnum;
import com.h4rsh_prog.payment_validation_service.exception.ErrorController.ErrorResponse;
import com.h4rsh_prog.payment_validation_service.exception.dto.Error;

import lombok.extern.slf4j.Slf4j;

@RestControllerAdvice 
@Slf4j
public class ErrorController {

    @ExceptionHandler(exception = Error.class)
    public ResponseEntity<ErrorResponse> sendErrorResponse(Error error){
        return generateErrorResponse(error);
    }
    @ExceptionHandler(exception = HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> sendInvalidRequestBody(HttpMessageNotReadableException e){
        Error error = ErrorEnum.INVALID_REQUEST_BODY.getError();
        return generateErrorResponse(error);
    }
    @ExceptionHandler(exception = Exception.class)
    public ResponseEntity<ErrorResponse> getDefaultErrorResponse(Exception e) {
        e.printStackTrace();
        log.error(e.toString());
        Error error = ErrorEnum.GLOBAL_EXCEPTION.getError();
        return generateErrorResponse(error);
    }
    record ErrorResponse(String ErrorCode, String ErrorMessage) {}

    public static ResponseEntity<ErrorResponse> generateErrorResponse(Error error) {
        return ResponseEntity.status(error.getStatus()).body(new ErrorResponse(error.getCode(), error.getMessage()));
    }
}